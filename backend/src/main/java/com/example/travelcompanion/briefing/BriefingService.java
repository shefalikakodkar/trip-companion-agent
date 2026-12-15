package com.example.travelcompanion.briefing;

import com.example.travelcompanion.reservation.ReservationService;
import com.example.travelcompanion.trip.TripService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class BriefingService {
    private final BriefingRepository briefings;
    private final TripService trips;
    private final ReservationService reservations;

    public BriefingService(BriefingRepository briefings, TripService trips,
                           ReservationService reservations) {
        this.briefings = briefings; this.trips = trips; this.reservations = reservations;
    }

    public Briefing latest(UUID tripId) {
        trips.findById(tripId);
        return briefings.findFirstByTripIdOrderByGeneratedAtDesc(tripId).orElse(null);
    }

    @Transactional
    public Briefing generatePlaceholder(UUID tripId, LocalDate date) {
        var trip = trips.findById(tripId);
        var items = reservations.findForTrip(tripId);
        StringBuilder text = new StringBuilder("This is a prototype briefing. Live weather, route, and flight data are not connected yet.\n\n");
        text.append("Trip: ").append(trip.getName()).append("\n");
        text.append("Destination: ").append(trip.getPrimaryDestination()).append("\n");
        text.append("Date: ").append(date).append("\n\n");
        text.append("Reservations currently on file:\n");
        if (items.isEmpty()) text.append("- No reservations have been imported yet.\n");
        items.forEach(r -> text.append("- ").append(r.getReservationType()).append(": ")
                .append(r.getTitle()).append(" — ").append(r.getStartsAt()).append("\n"));
        return briefings.save(new Briefing(trip, date, text.toString(), "PLACEHOLDER"));
    }
}
