package com.example.travelcompanion.briefing;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface BriefingRepository extends JpaRepository<Briefing, UUID> {
    Optional<Briefing> findFirstByTripIdOrderByGeneratedAtDesc(UUID tripId);
}
