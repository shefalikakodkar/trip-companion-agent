package com.example.travelcompanion.reservation;

import com.example.travelcompanion.trip.TripService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {
    private final ReservationRepository repository;
    private final TripService trips;

    public ReservationService(ReservationRepository repository, TripService trips) {
        this.repository = repository; this.trips = trips;
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> findForTrip(UUID tripId) {
        trips.requireOwnedTrip(tripId);
        return repository.findByTripIdOrderByStartsAtAsc(tripId).stream()
                .map(ReservationResponse::from).toList();
    }

    @Transactional
    public ReservationResponse create(UUID tripId, ReservationRequest request) {
        var trip = trips.requireOwnedTrip(tripId);
        Reservation saved = repository.save(new Reservation(trip, request.reservationType(), request.title(),
                request.provider(), request.confirmationNumber(), request.traveler(),
                request.startsAt(), request.endsAt(), request.location(), request.sourceEmailId()));
        return ReservationResponse.from(saved);
    }
}
