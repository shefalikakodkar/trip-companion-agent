package com.example.travelcompanion.reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    List<Reservation> findByTripIdOrderByStartsAtAsc(UUID tripId);
}
