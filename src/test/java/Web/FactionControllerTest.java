package Web;

import Units.Factions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FactionController.class)
class FactionControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsFactionDisplayNames() throws Exception {
        mockMvc.perform(get("/api/factions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(Factions.values().length))
                .andExpect(jsonPath("$[0]").value("Beastman"));
    }
}
