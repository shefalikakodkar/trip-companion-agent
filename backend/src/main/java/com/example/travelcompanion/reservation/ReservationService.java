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

    public List<Reservation> findForTrip(UUID tripId) {
        trips.findById(tripId);
        return repository.findByTripIdOrderByStartsAtAsc(tripId);
    }

    @Transactional
    public Reservation create(UUID tripId, ReservationRequest request) {
        var trip = trips.findById(tripId);
        return repository.save(new Reservation(trip, request.reservationType(), request.title(),
                request.provider(), request.confirmationNumber(), request.traveler(),
                request.startsAt(), request.endsAt(), request.location(), request.sourceEmailId()));
    }
}
