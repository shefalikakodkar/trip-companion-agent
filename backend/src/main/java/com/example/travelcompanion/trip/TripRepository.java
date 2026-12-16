package com.example.travelcompanion.trip;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TripRepository extends JpaRepository<Trip, UUID> {
    List<Trip> findAllByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
    Optional<Trip> findByIdAndOwnerId(UUID id, UUID ownerId);
    List<Trip> findAllByOwnerIsNull();
}