package Web;

import Units.Factions;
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

@RestController
public class FactionController {
    private final ObjectMapper mapper = new ObjectMapper();
    private final Traits traits = Traits.getInstance();
    private volatile HashMap<Factions, HashMap<Tier, List<JsonNode>>> factionUnitsByTier;

    @GetMapping("/api/factions")
    public List<String> getFactions() {
        return Arrays.stream(Factions.values()).map(Factions::toString).toList();
    }

    @GetMapping(value = "/api/traits/{traitName}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getTraitDescription(@PathVariable String traitName) {
        Trait trait = traits.getTrait(traitName);
        if (trait == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(trait.getTraitDescription());
    }

    @GetMapping(value = "/api/factions/{faction}/units", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getFactionUnits(@PathVariable String faction) throws IOException {
        Factions selected = Factions.fromDisplayName(faction);
        loadFactionUnitsIfNeeded();
        HashMap<Tier, List<JsonNode>> unitsByTier = factionUnitsByTier.get(selected);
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

            HashMap<Factions, HashMap<Tier, List<JsonNode>>> loaded = new HashMap<>();
            for (Factions faction : Factions.values()) {
                HashMap<Tier, List<JsonNode>> unitsByTier = new HashMap<>();
                for (Tier tier : Tier.values()) unitsByTier.put(tier, new ArrayList<>());
                loaded.put(faction, unitsByTier);
            }

            Path squadDirectory = Path.of("squads");
            if (Files.isDirectory(squadDirectory)) {
                try (var files = Files.list(squadDirectory)) {
                    for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                        JsonNode squad = mapper.readTree(file.toFile());
                        Factions squadFaction = Factions.fromDisplayName(squad.path("faction").asText());
                        Tier squadTier = Tier.fromDisplayName(squad.path("tier").asText());
                        loaded.get(squadFaction).get(squadTier).add(squad);
                    }
                }
            }
            factionUnitsByTier = loaded;
        }
    }

}
