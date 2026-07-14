package com.example.routing.data;

import com.example.routing.model.CountryData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RemoteCountryDataProviderTest {

    @Test
    void loadsCountryCodesAndBordersFromLocalFixture() {
        String url = Path.of("src", "test", "resources", "fixtures", "countries-test.json")
                .toAbsolutePath()
                .toUri()
                .toString();

        RemoteCountryDataProvider provider = new RemoteCountryDataProvider(url, new ObjectMapper());
        List<CountryData> countries = provider.loadCountries();

        assertThat(countries).extracting(CountryData::cca3)
                .containsExactly("CZE", "AUT", "ITA", "ISL");
        assertThat(countries.get(0).borders()).containsExactly("AUT", "ITA");
        assertThat(countries.get(1).borders()).containsExactly("CZE", "ITA");
        assertThat(countries.get(2).borders()).containsExactly("AUT");
        assertThat(countries.get(3).borders()).isNull();
    }
}
