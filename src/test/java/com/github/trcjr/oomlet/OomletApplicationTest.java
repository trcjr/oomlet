package com.github.trcjr.oomlet;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OomletApplicationTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HealthToggleService healthToggleService;

    @Test
    void contextLoads() {
        assertNotNull(context.getBean(OomletApplication.class));
    }

    @Test
    void healthToggleUpdatesActuatorHealth() throws Exception {
        try {
            mockMvc.perform(post("/api/health-toggle/disable"))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.status").value("DOWN"));

            mockMvc.perform(post("/api/health-toggle/enable"))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        } finally {
            healthToggleService.setHealthy(true);
        }
    }

    @Test
    void memoryResponseUsesJsonSerialization() throws Exception {
        mockMvc.perform(get("/api/allocate-memory").param("bytes", "0")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.requestedBytes").value(0))
                .andExpect(jsonPath("$.allocatedBytes").value(0))
                .andExpect(jsonPath("$.failedBytes").value(0));
    }
}
