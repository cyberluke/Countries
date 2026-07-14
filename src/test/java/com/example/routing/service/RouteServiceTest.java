package com.example.routing.service;

import com.example.routing.data.CountryGraph;
import com.example.routing.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RouteServiceTest {

    private final RouteService service = new RouteService(CountryGraph.of(buildGraph()));

    @Test
    void findsDirectNeighborRoute() {
        assertThat(service.findRoute("CZE", "AUT")).containsExactly("CZE", "AUT");
    }

    @Test
    void findsMultiCountryRoute() {
        assertThat(service.findRoute("CZE", "ITA")).containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void choosesShortestRoute() {
        assertThat(service.findRoute("CZE", "HUN")).containsExactly("CZE", "POL", "HUN");
    }

    @Test
    void failsWhenNoRouteExists() {
        assertThatThrownBy(() -> service.findRoute("CZE", "ISL"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("No land route exists between CZE and ISL");
    }

    @Test
    void failsForUnknownOrigin() {
        assertThatThrownBy(() -> service.findRoute("XXX", "CZE"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Unknown country code: XXX");
    }

    @Test
    void failsForUnknownDestination() {
        assertThatThrownBy(() -> service.findRoute("CZE", "XXX"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Unknown country code: XXX");
    }

    @Test
    void returnsSingleCountryRouteForSameOriginAndDestination() {
        assertThat(service.findRoute("cze", "CZe")).containsExactly("CZE");
    }

    @Test
    void terminatesOnCycles() {
        assertThat(service.findRoute("CZE", "ITA")).containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void handlesCountryWithNoBorders() {
        assertThatThrownBy(() -> service.findRoute("ISL", "CZE"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("No land route exists between ISL and CZE");
    }

    @Test
    void validatesMalformedCountryCodes() {
        assertThatThrownBy(() -> service.findRoute("CZ", "ITA"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Malformed country code: CZ");
    }

    private static LinkedHashMap<String, List<String>> buildGraph() {
        LinkedHashMap<String, List<String>> graph = new LinkedHashMap<>();
        graph.put("CZE", List.of("AUT", "POL"));
        graph.put("AUT", List.of("CZE", "ITA", "X1"));
        graph.put("ITA", List.of("AUT"));
        graph.put("X1", List.of("AUT", "X2"));
        graph.put("X2", List.of("X1", "HUN"));
        graph.put("POL", List.of("CZE", "HUN"));
        graph.put("HUN", List.of("POL", "X2"));
        graph.put("ISL", List.of());
        return graph;
    }
}
