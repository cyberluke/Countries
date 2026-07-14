package com.example.routing.data;

import com.example.routing.model.CountryData;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CountryGraph {

    private final Map<String, List<String>> adjacency;

    private CountryGraph(Map<String, List<String>> adjacency) {
        this.adjacency = adjacency;
    }

    public static CountryGraph from(Collection<CountryData> countries) {
        LinkedHashMap<String, LinkedHashSet<String>> builder = new LinkedHashMap<>();
        LinkedHashSet<String> knownCodes = new LinkedHashSet<>();
        for (CountryData country : countries) {
            if (country == null || country.cca3() == null) {
                continue;
            }
            String code = country.cca3().toUpperCase(Locale.ROOT);
            knownCodes.add(code);
            builder.computeIfAbsent(code, key -> new LinkedHashSet<>());
        }
        for (CountryData country : countries) {
            if (country == null || country.cca3() == null) {
                continue;
            }
            String code = country.cca3().toUpperCase(Locale.ROOT);
            LinkedHashSet<String> neighbors = builder.computeIfAbsent(code, key -> new LinkedHashSet<>());
            List<String> borders = country.borders();
            if (borders == null) {
                continue;
            }
            for (String border : borders) {
                if (border == null) {
                    continue;
                }
                String neighbor = border.toUpperCase(Locale.ROOT);
                if (knownCodes.contains(neighbor) && !neighbor.equals(code)) {
                    neighbors.add(neighbor);
                }
            }
        }
        LinkedHashMap<String, List<String>> immutable = new LinkedHashMap<>();
        for (Map.Entry<String, LinkedHashSet<String>> entry : builder.entrySet()) {
            immutable.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return new CountryGraph(Collections.unmodifiableMap(immutable));
    }

    public static CountryGraph of(Map<String, List<String>> adjacency) {
        LinkedHashMap<String, List<String>> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : adjacency.entrySet()) {
            if (entry.getKey() == null) {
                continue;
            }
            String code = entry.getKey().toUpperCase(Locale.ROOT);
            List<String> neighbors = entry.getValue() == null ? List.of() : entry.getValue();
            ArrayList<String> normalizedNeighbors = new ArrayList<>(neighbors.size());
            for (String neighbor : neighbors) {
                if (neighbor != null) {
                    normalizedNeighbors.add(neighbor.toUpperCase(Locale.ROOT));
                }
            }
            normalized.put(code, List.copyOf(normalizedNeighbors));
        }
        return new CountryGraph(Collections.unmodifiableMap(normalized));
    }

    public boolean contains(String countryCode) {
        return adjacency.containsKey(countryCode.toUpperCase(Locale.ROOT));
    }

    public List<String> neighborsOf(String countryCode) {
        return adjacency.getOrDefault(countryCode.toUpperCase(Locale.ROOT), List.of());
    }

    public Set<String> countries() {
        return adjacency.keySet();
    }
}
