package com.example.routing.data;

import com.example.routing.model.CountryData;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Component
public class RemoteCountryDataProvider implements CountryDataProvider {

    private static final TypeReference<List<CountryData>> COUNTRY_LIST = new TypeReference<>() {
    };

    private final String dataUrl;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public RemoteCountryDataProvider(@Value("${countries.data-url}") String dataUrl, ObjectMapper objectMapper) {
        this.dataUrl = dataUrl;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newHttpClient();
    }

    @Override
    public List<CountryData> loadCountries() {
        try {
            URI uri = URI.create(dataUrl);
            String scheme = uri.getScheme();
            String body = switch (scheme == null ? "" : scheme) {
                case "file" -> Files.readString(Path.of(uri));
                case "http", "https" -> fetchRemote(uri);
                default -> throw new IllegalStateException("Unsupported country data URL scheme: " + scheme);
            };
            List<CountryData> countries = objectMapper.readValue(body, COUNTRY_LIST);
            return List.copyOf(countries == null ? List.of() : countries);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Invalid country data URL: " + dataUrl, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while loading country data from " + dataUrl, e);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to parse country data from " + dataUrl, e);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read country data from " + dataUrl, e);
        }
    }

    private String fetchRemote(URI uri) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Failed to load country data from " + dataUrl
                    + ": HTTP " + response.statusCode());
        }
        return response.body();
    }
}
