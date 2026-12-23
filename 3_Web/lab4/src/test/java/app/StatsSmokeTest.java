package app;

import app.config.WebConfig;
import app.store.ResultsStore;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = WebConfig.class)
class StatsSmokeTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ResultsStore resultsStore;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // контекст кешируется между тест-классами, состояние хранилища течёт -- сбрасываем вручную
        resultsStore.clear();
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void statsRendersCounters() throws Exception {
        mockMvc.perform(post("/check").param("x", "0.5").param("y", "0.5").param("r", "2"));
        mockMvc.perform(post("/check").param("x", "0").param("y", "1").param("r", "2"));
        mockMvc.perform(post("/check").param("x", "-4").param("y", "-4").param("r", "2"));

        // числа подобраны разными (total=3, hits=2, misses=1), чтобы перепутанные счётчики не прошли ассерты
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.matchesPattern("(?s).*Всего точек</dt>\\s*<dd>3</dd>.*")))
                .andExpect(content().string(Matchers.matchesPattern("(?s).*Попаданий</dt>\\s*<dd>2</dd>.*")))
                .andExpect(content().string(Matchers.matchesPattern("(?s).*Промахов</dt>\\s*<dd>1</dd>.*")))
                .andExpect(content().string(Matchers.containsString("Последняя очистка")))
                .andExpect(content().string(Matchers.containsString("Очистить состояние")));
    }

    @Test
    void clearResetsStateAndSetsDate() throws Exception {
        mockMvc.perform(post("/check").param("x", "0").param("y", "0").param("r", "1"));

        mockMvc.perform(post("/stats/clear"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stats"));

        mockMvc.perform(get("/workspace"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-hit="))));

        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.matchesPattern("(?s).*Всего точек</dt>\\s*<dd>0</dd>.*")));
    }
}
