package com.example.travelcompanion.domain.briefing;
import java.util.Optional;
import java.util.UUID;
public interface BriefingRepositoryPort {
 Optional<Briefing> findLatestByTripId(UUID tripId);
 Briefing save(Briefing briefing);
}
