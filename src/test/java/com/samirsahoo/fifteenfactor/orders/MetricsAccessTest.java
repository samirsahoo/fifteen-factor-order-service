package com.samirsahoo.fifteenfactor.orders;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MetricsAccessTest {

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @AutoConfigureObservability
    class ByDefault {

        @Autowired
        private MockMvc mockMvc;

        @Test
        void metricsRequireAToken() throws Exception {
            mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @SpringBootTest(properties = "app.security.public-metrics=true")
    @AutoConfigureMockMvc
    @AutoConfigureObservability
    class WhenPublicMetricsAreEnabled {

        @Autowired
        private MockMvc mockMvc;

        @Test
        void metricsCanBeScrapedWithoutAToken() throws Exception {
            mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isOk());
        }

        @Test
        void ordersStillRequireAToken() throws Exception {
            mockMvc.perform(get("/orders")).andExpect(status().isUnauthorized());
        }
    }
}
