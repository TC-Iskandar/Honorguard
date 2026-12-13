package Web;

import Units.Factions;
import Units.Squad;
import Units.SquadJson;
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

@RestController
public class FactionController {
    private volatile HashMap<Factions, HashMap<Tier, List<UnitSummary>>> factionUnitsByTier;

    public record UnitSummary(String name, String tier) {}

    @GetMapping("/api/factions")
    public List<String> getFactions() {
        return Arrays.stream(Factions.values()).map(Factions::toString).toList();
    }

    @GetMapping("/api/factions/{faction}/units")
    public List<UnitSummary> getFactionUnits(@PathVariable String faction) throws IOException {
        Factions selected = Factions.fromDisplayName(faction);
        loadFactionUnitsIfNeeded();
        HashMap<Tier, List<UnitSummary>> unitsByTier = factionUnitsByTier.get(selected);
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

            HashMap<Factions, HashMap<Tier, List<UnitSummary>>> loaded = new HashMap<>();
            for (Factions faction : Factions.values()) {
                HashMap<Tier, List<UnitSummary>> unitsByTier = new HashMap<>();
                for (Tier tier : Tier.values()) unitsByTier.put(tier, new ArrayList<>());
                loaded.put(faction, unitsByTier);
            }

            Path squadDirectory = Path.of("squads");
            if (Files.isDirectory(squadDirectory)) {
                try (var files = Files.list(squadDirectory)) {
                    for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                        Squad squad = SquadJson.load(file);
                        loaded.get(squad.getFaction()).get(squad.getTier()).add(
                                new UnitSummary(squad.getSquadType(), squad.getTier().toString())
                        );
                    }
                }
            }
            factionUnitsByTier = loaded;
        }
    }
}
