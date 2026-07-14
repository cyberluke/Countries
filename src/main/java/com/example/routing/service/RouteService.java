package com.example.routing.service;

import com.example.routing.data.CountryGraph;
import com.example.routing.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;

@Service
public class RouteService {

    private static final String CODE_PATTERN = "^[A-Za-z]{3}$";

    private final CountryGraph countryGraph;

    public RouteService(CountryGraph countryGraph) {
        this.countryGraph = countryGraph;
    }

    public List<String> findRoute(String origin, String destination) {
        String start = normalizeCode(origin);
        String target = normalizeCode(destination);

        if (!countryGraph.contains(start)) {
            throw new BadRequestException("Unknown country code: " + start);
        }
        if (!countryGraph.contains(target)) {
            throw new BadRequestException("Unknown country code: " + target);
        }
        if (start.equals(target)) {
            return List.of(start);
        }

        Queue<String> queue = new ArrayDeque<>();
        LinkedHashSet<String> visited = new LinkedHashSet<>();
        Map<String, String> predecessor = new HashMap<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.remove();
            for (String neighbor : countryGraph.neighborsOf(current)) {
                if (visited.contains(neighbor)) {
                    continue;
                }
                visited.add(neighbor);
                predecessor.put(neighbor, current);
                if (neighbor.equals(target)) {
                    return reconstructRoute(predecessor, start, target);
                }
                queue.add(neighbor);
            }
        }

        throw new BadRequestException("No land route exists between " + start + " and " + target);
    }

    private static List<String> reconstructRoute(Map<String, String> predecessor, String start, String target) {
        ArrayList<String> route = new ArrayList<>();
        String current = target;
        route.add(current);
        while (!current.equals(start)) {
            current = predecessor.get(current);
            if (current == null) {
                throw new BadRequestException("No land route exists between " + start + " and " + target);
            }
            route.add(current);
        }
        java.util.Collections.reverse(route);
        return List.copyOf(route);
    }

    private static String normalizeCode(String code) {
        if (code == null || !code.matches(CODE_PATTERN)) {
            throw new BadRequestException("Malformed country code: " + code);
        }
        return code.toUpperCase(Locale.ROOT);
    }
}
