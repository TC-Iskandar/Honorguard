package Web;

import Units.Factions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class FactionController {
    @GetMapping("/api/factions")
    public List<String> getFactions() {
        return Arrays.stream(Factions.values()).map(Factions::toString).toList();
    }
}
