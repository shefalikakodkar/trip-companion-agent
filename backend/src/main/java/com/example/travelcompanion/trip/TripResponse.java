package com.example.travelcompanion.trip;

import com.example.travelcompanion.domain.trip.Trip;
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
    public static TripResponse from(com.example.travelcompanion.trip.Trip entity) {
        return from(TripDomainMapper.toDomain(entity));
    }

    public static TripResponse from(Trip trip) {
        return new TripResponse(trip.id(), trip.name(), trip.destination().value(),
                trip.dates().startDate(), trip.dates().endDate(), trip.createdAt());
    }
}
