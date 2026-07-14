package com.example.routing.data;

import com.example.routing.model.CountryData;

import java.util.List;

public interface CountryDataProvider {
    List<CountryData> loadCountries();
}
