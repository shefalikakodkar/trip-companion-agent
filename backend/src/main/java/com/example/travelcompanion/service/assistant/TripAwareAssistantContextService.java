package com.example.travelcompanion.service.assistant;

import com.example.travelcompanion.domain.trip.Trip;
import com.example.travelcompanion.domain.trip.TripRepositoryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TripAwareAssistantContextService implements AssistantContextService {
    private final TripRepositoryPort trips;

    public TripAwareAssistantContextService(TripRepositoryPort trips) {
        this.trips = trips;
    }

    @Override
    public Map<String, Object> buildFor(UUID userId) {
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> relevantTrips = trips.findAllByOwnerId(userId).stream()
                .filter(trip -> isCurrentOrFutureTrip(trip, today))
                .map(this::toContext)
                .toList();
        return Map.of(
                "authenticatedUserId", userId.toString(),
                "today", today.toString(),
                "relevantTrips", relevantTrips);
    }

    private boolean isCurrentOrFutureTrip(Trip trip, LocalDate today) {
        var dates = trip.dates();
        boolean hasAnyDate = dates.startDate() != null || dates.endDate() != null;
        boolean hasNotEnded = dates.endDate() == null || !dates.endDate().isBefore(today);
        return hasAnyDate && hasNotEnded;
    }

    private Map<String, Object> toContext(Trip trip) {
        Map<String, Object> context = new HashMap<>();
        context.put("tripId", trip.id().toString());
        context.put("name", trip.name());
        context.put("destination", trip.destination().value());
        context.put("startDate", trip.dates().startDate() == null ? null : trip.dates().startDate().toString());
        context.put("endDate", trip.dates().endDate() == null ? null : trip.dates().endDate().toString());
        return context;
    }
}
