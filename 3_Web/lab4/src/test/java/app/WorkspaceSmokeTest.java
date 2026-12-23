package app;

import app.config.WebConfig;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = WebConfig.class)
class WorkspaceSmokeTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void rootRedirectsToWorkspace() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workspace"));
    }

    @Test
    void checkReturnsJsonForHit() throws Exception {
        mockMvc.perform(post("/check").param("x", "0.5").param("y", "0.5").param("r", "2"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.hit").value(true))
                .andExpect(jsonPath("$.checkedAtText").isNotEmpty());
    }

    @Test
    void checkReturnsJsonForMiss() throws Exception {
        mockMvc.perform(post("/check").param("x", "-2").param("y", "2").param("r", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hit").value(false));
    }

    @Test
    void invalidRIsRejectedWith400() throws Exception {
        mockMvc.perform(post("/check").param("x", "0").param("y", "0").param("r", "6"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void fractionalRIsRejectedWith400() throws Exception {
        mockMvc.perform(post("/check").param("x", "0").param("y", "0").param("r", "2.5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void outOfRangeXIsRejectedWith400() throws Exception {
        mockMvc.perform(post("/check").param("x", "6").param("y", "0").param("r", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void outOfRangeYIsRejectedWith400() throws Exception {
        mockMvc.perform(post("/check").param("x", "0").param("y", "4").param("r", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void missingParamIsRejectedWithJson400() throws Exception {
        mockMvc.perform(post("/check").param("x", "0").param("r", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void nonNumericXIsRejectedWith400() throws Exception {
        mockMvc.perform(post("/check").param("x", "abc").param("y", "0").param("r", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void workspaceRendersFormAndHistory() throws Exception {
        mockMvc.perform(get("/workspace"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Результаты проверок")))
                .andExpect(content().string(Matchers.containsString("Координата X")))
                .andExpect(content().string(Matchers.containsString("type=\"checkbox\"")))
                .andExpect(content().string(Matchers.containsString("type=\"radio\"")));
    }

    @Test
    void workspaceShowsStoredResultsAfterChecks() throws Exception {
        mockMvc.perform(post("/check").param("x", "0").param("y", "0").param("r", "1"));
        mockMvc.perform(get("/workspace"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("data-hit=\"true\"")));
    }
}
