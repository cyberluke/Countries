package com.example.routing.config;

import com.example.routing.data.CountryDataProvider;
import com.example.routing.data.CountryGraph;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CountryGraphConfiguration {

    @Bean
    CountryGraph countryGraph(CountryDataProvider countryDataProvider) {
        return CountryGraph.from(countryDataProvider.loadCountries());
    }
}
