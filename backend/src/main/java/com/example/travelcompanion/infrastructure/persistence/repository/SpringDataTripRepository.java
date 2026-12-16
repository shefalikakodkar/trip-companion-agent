package com.example.travelcompanion.infrastructure.persistence.repository;
import com.example.travelcompanion.infrastructure.persistence.entity.TripEntity;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface SpringDataTripRepository extends JpaRepository<TripEntity,UUID>{
 List<TripEntity> findAllByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
 Optional<TripEntity> findByIdAndOwnerId(UUID id,UUID ownerId);
 List<TripEntity> findAllByOwnerIsNull();
}
