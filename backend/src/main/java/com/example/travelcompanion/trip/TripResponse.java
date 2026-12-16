package com.example.travelcompanion.trip;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TripResponse(
        UUID id,
        String name,
        String primaryDestination,
        LocalDate startDate,
        LocalDate endDate,
        Instant createdAt
) {
    public static TripResponse from(Trip trip) {
        return new TripResponse(trip.getId(), trip.getName(), trip.getPrimaryDestination(),
                trip.getStartDate(), trip.getEndDate(), trip.getCreatedAt());
    }
}
