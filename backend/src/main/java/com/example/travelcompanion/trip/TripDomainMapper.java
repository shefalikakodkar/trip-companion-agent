package com.example.travelcompanion.trip;

import com.example.travelcompanion.domain.trip.Destination;
import com.example.travelcompanion.domain.trip.Trip;

/** Maps between the persistence representation and the domain aggregate. */
public final class TripDomainMapper {
    private TripDomainMapper() {}

    public static Trip toDomain(com.example.travelcompanion.trip.Trip entity) {
        return Trip.reconstitute(entity.getId(), entity.getName(),
                new Destination(entity.getPrimaryDestination()), entity.getStartDate(),
                entity.getEndDate(), entity.getCreatedAt());
    }

    public static com.example.travelcompanion.trip.Trip toNewEntity(Trip trip,
            com.example.travelcompanion.user.AppUser owner) {
        return new com.example.travelcompanion.trip.Trip(trip.name(), trip.destination().value(),
                trip.dates().startDate(), trip.dates().endDate(), owner);
    }
}
