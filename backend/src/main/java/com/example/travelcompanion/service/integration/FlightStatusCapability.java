package com.example.travelcompanion.service.integration;

import java.time.LocalDate;

public interface FlightStatusCapability {
    String lookup(String flightNumber, LocalDate departureDate);
}
