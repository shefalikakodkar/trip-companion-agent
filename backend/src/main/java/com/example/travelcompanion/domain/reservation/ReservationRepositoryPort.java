package com.example.travelcompanion.domain.reservation;
import java.util.List;
import java.util.UUID;
public interface ReservationRepositoryPort {
 List<Reservation> findByTripId(UUID tripId);
 Reservation save(Reservation reservation);
}
