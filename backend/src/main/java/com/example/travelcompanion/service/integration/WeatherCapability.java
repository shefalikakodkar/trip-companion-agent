package com.example.travelcompanion.service.integration;

import java.time.LocalDate;

public interface WeatherCapability {
    String forecast(String location, LocalDate date);
}
