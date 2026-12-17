package Web;

import Units.Factions;
import Units.FactionRoster;
import Units.Squad;
import Units.SquadJson;
import Units.SubFactions;
import Units.Tier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashSet;

@RestController
public class FactionController {
    private volatile Map<String, HashMap<Tier, List<UnitSummary>>> factionUnitsByTier;

    public record UnitSummary(String name, String tier) {}

    @GetMapping("/api/factions")
    public List<String> getFactions() {
        return Arrays.stream(Factions.values()).map(Factions::toString).toList();
    }

    @GetMapping("/api/factions/{faction}/subfactions")
    public List<String> getSubFactions(@PathVariable String faction) {
        return SubFactions.forFaction(Factions.fromDisplayName(faction)).stream().map(SubFactions::toString).toList();
    }

    @GetMapping("/api/factions/{faction}/units")
    public List<UnitSummary> getFactionUnits(@PathVariable String faction) throws IOException {
        Factions selected = Factions.fromDisplayName(faction);
        loadFactionUnitsIfNeeded();
        return unitsFor(selected.toString());
    }

    @GetMapping("/api/factions/{faction}/subfactions/{subFaction}/units")
    public List<UnitSummary> getSubFactionUnits(@PathVariable String faction, @PathVariable String subFaction) throws IOException {
        Factions selected = Factions.fromDisplayName(faction);
        SubFactions canonicalSubFaction = SubFactions.fromDisplayName(selected, subFaction);
        loadFactionUnitsIfNeeded();
        return unitsFor(selected + "/" + canonicalSubFaction);
    }

    private List<UnitSummary> unitsFor(String roster) {
        HashMap<Tier, List<UnitSummary>> unitsByTier = factionUnitsByTier.get(roster);
        List<UnitSummary> units = Arrays.stream(Tier.values())
                .flatMap(tier -> unitsByTier.get(tier).stream()
                        .sorted(Comparator.comparing(UnitSummary::name)))
                .toList();
        return units;
    }

    private void loadFactionUnitsIfNeeded() throws IOException {
        if (factionUnitsByTier != null) return;
        synchronized (this) {
            if (factionUnitsByTier != null) return;

            HashMap<String, HashMap<Tier, List<UnitSummary>>> loaded = new HashMap<>();
            for (Factions faction : Factions.values()) {
                loaded.put(faction.toString(), emptyTiers());
                for (SubFactions subFaction : SubFactions.forFaction(faction))
                    loaded.put(faction + "/" + subFaction, emptyTiers());
            }

            Path squadDirectory = Path.of("squads");
            if (Files.isDirectory(squadDirectory)) {
                try (var files = Files.list(squadDirectory)) {
                    for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                        Squad squad = SquadJson.load(file);
                        LinkedHashSet<String> rosters = new LinkedHashSet<>();
                        squad.getAvailableTo().stream().map(FactionRoster::fromDisplayName).map(FactionRoster::toString).forEach(rosters::add);
                        UnitSummary summary = new UnitSummary(squad.getSquadType(), squad.getTier().toString());
                        for (String roster : rosters) {
                            loaded.get(roster).get(squad.getTier()).add(summary);
                        }
                    }
                }
            }
            factionUnitsByTier = loaded;
        }
    }

    private HashMap<Tier, List<UnitSummary>> emptyTiers() {
        HashMap<Tier, List<UnitSummary>> tiers = new HashMap<>();
        for (Tier tier : Tier.values()) tiers.put(tier, new ArrayList<>());
        return tiers;
    }
}
