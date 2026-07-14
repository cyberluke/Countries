package com.example.routing.controller;

import com.example.routing.data.CountryGraph;
import com.example.routing.exception.ApiExceptionHandler;
import com.example.routing.service.RouteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.LinkedHashMap;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoutingController.class)
@Import({RouteService.class, ApiExceptionHandler.class, RoutingControllerTest.GraphTestConfig.class})
class RoutingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsValidRoute() throws Exception {
        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void returnsBadRequestForImpossibleRoute() throws Exception {
        mockMvc.perform(get("/routing/CZE/ISL"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("No land route exists between CZE and ISL"));
    }

    @Test
    void returnsBadRequestForUnknownCountryCodes() throws Exception {
        mockMvc.perform(get("/routing/CZE/XXX"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Unknown country code: XXX"));
    }

    @Test
    void acceptsLowercasePathVariablesAndNormalizesThem() throws Exception {
        mockMvc.perform(get("/routing/cze/aut"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"));
    }

    @Test
    void returnsStructuredErrorForMalformedCodes() throws Exception {
        mockMvc.perform(get("/routing/CZ/ITA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Malformed country code: CZ"));
    }

    @TestConfiguration
    static class GraphTestConfig {

        @Bean
        CountryGraph countryGraph() {
            LinkedHashMap<String, List<String>> graph = new LinkedHashMap<>();
            graph.put("CZE", List.of("AUT"));
            graph.put("AUT", List.of("CZE", "ITA"));
            graph.put("ITA", List.of("AUT"));
            graph.put("ISL", List.of());
            return CountryGraph.of(graph);
        }
    }
}
