package Web;

import Units.Factions;
import Units.FactionRoster;
import Units.SubFactions;
import Units.Tier;
import Units.Trait;
import Units.Traits;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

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
    private final ObjectMapper mapper = new ObjectMapper();
    private final Traits traits = Traits.getInstance();
    private volatile Map<String, HashMap<Tier, List<JsonNode>>> factionUnitsByTier;

    @GetMapping("/api/factions")
    public List<String> getFactions() {
        return Arrays.stream(Factions.values()).map(Factions::toString).toList();
    }

    @GetMapping("/api/factions/{faction}/subfactions")
    public List<String> getSubFactions(@PathVariable String faction) {
        return SubFactions.forFaction(Factions.fromDisplayName(faction)).stream().map(SubFactions::toString).toList();
    }

    @GetMapping(value = "/api/factions/{faction}/units", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getFactionUnits(@PathVariable String faction) throws IOException {
        Factions selected = Factions.fromDisplayName(faction);
        loadFactionUnitsIfNeeded();
        return unitsFor(selected.toString());
    }

    @GetMapping("/api/factions/{faction}/subfactions/{subFaction}/units")
    public ResponseEntity<String> getSubFactionUnits(@PathVariable String faction, @PathVariable String subFaction) throws IOException {
        Factions selected = Factions.fromDisplayName(faction);
        SubFactions canonicalSubFaction = SubFactions.fromDisplayName(selected, subFaction);
        loadFactionUnitsIfNeeded();
        return unitsFor(selected + "/" + canonicalSubFaction);
    }

    @GetMapping(value = "/api/traits/{traitName}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getTraitDescription(@PathVariable String traitName) {
        Trait trait = traits.getTrait(traitName);
        if (trait == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(trait.getTraitDescription());
    }

    private ResponseEntity<String> unitsFor(String roster) throws IOException {
        HashMap<Tier, List<JsonNode>> unitsByTier = factionUnitsByTier.get(roster);
        List<JsonNode> units = Arrays.stream(Tier.values())
                .flatMap(tier -> unitsByTier.get(tier).stream()
                        .sorted(Comparator.comparing(unit -> unit.path("squadType").asText())))
                .toList();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(mapper.writeValueAsString(units));
    }

    private void loadFactionUnitsIfNeeded() throws IOException {
        if (factionUnitsByTier != null) return;
        synchronized (this) {
            if (factionUnitsByTier != null) return;

            HashMap<String, HashMap<Tier, List<JsonNode>>> loaded = new HashMap<>();
            for (Factions faction : Factions.values()) {
                loaded.put(faction.toString(), emptyTiers());
                for (SubFactions subFaction : SubFactions.forFaction(faction))
                    loaded.put(faction + "/" + subFaction, emptyTiers());
            }

            Path squadDirectory = Path.of("squads");
            if (Files.isDirectory(squadDirectory)) {
                try (var files = Files.list(squadDirectory)) {
                    for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                        JsonNode squad = mapper.readTree(file.toFile());
                        Tier squadTier = Tier.fromDisplayName(squad.path("tier").asText());
                        LinkedHashSet<String> rosters = new LinkedHashSet<>();
                        squad.path("availableTo").forEach(roster -> rosters.add(
                                FactionRoster.fromDisplayName(roster.asText()).toString()));
                        for (String roster : rosters) {
                            HashMap<Tier, List<JsonNode>> unitsByTier = loaded.get(roster);
                            if (unitsByTier != null) unitsByTier.get(squadTier).add(squad);
                        }
                    }
                }
            }
            factionUnitsByTier = loaded;
        }
    }

    private HashMap<Tier, List<JsonNode>> emptyTiers() {
        HashMap<Tier, List<JsonNode>> tiers = new HashMap<>();
        for (Tier tier : Tier.values()) tiers.put(tier, new ArrayList<>());
        return tiers;
    }
}
