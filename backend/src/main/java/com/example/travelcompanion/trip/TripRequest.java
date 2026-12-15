package com.example.travelcompanion.trip;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record TripRequest(
    @NotBlank String name,
    @NotBlank String primaryDestination,
    LocalDate startDate,
    LocalDate endDate
) {}
