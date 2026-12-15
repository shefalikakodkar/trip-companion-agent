package com.example.travelcompanion.trip;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record TripRequest(
    @NotBlank String name,
    @NotBlank String primaryDestination,
    LocalDate startDate,
    LocalDate endDate
) {
    @AssertTrue(message = "Trip end date must be on or after its start date.")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}
