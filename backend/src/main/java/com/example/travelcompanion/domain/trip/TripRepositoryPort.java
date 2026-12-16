package com.example.travelcompanion.domain.trip;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface TripRepositoryPort {
 List<Trip> findAllByOwnerId(UUID ownerId);
 Optional<Trip> findByIdAndOwnerId(UUID id, UUID ownerId);
 Trip save(Trip trip, UUID ownerId);
 List<Trip> assignUnownedTripsTo(UUID ownerId);
}
