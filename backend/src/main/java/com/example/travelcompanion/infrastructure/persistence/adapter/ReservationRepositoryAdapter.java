package com.example.travelcompanion.infrastructure.persistence.adapter;
import com.example.travelcompanion.domain.reservation.*;
import com.example.travelcompanion.infrastructure.persistence.entity.*;
import com.example.travelcompanion.infrastructure.persistence.repository.*;
import org.springframework.stereotype.Repository;import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Repository
public class ReservationRepositoryAdapter implements ReservationRepositoryPort {
 private final SpringDataReservationRepository reservations;private final SpringDataTripRepository trips;
 public ReservationRepositoryAdapter(SpringDataReservationRepository reservations,SpringDataTripRepository trips){this.reservations=reservations;this.trips=trips;}
 @Override @Transactional(readOnly=true) public List<Reservation> findByTripId(UUID tripId){
  return reservations.findByTripIdOrderByStartsAtAsc(tripId).stream().map(this::toDomain).toList();
 }
 @Override @Transactional public Reservation save(Reservation r){
  TripEntity trip=trips.findById(r.tripId()).orElseThrow(()->new IllegalArgumentException("Trip does not exist."));
  return toDomain(reservations.save(new ReservationEntity(trip,r.reservationType(),r.title(),r.provider(),r.confirmationNumber(),
   r.traveler(),r.startsAt(),r.endsAt(),r.location(),r.sourceEmailId())));
 }
 private Reservation toDomain(ReservationEntity e){return Reservation.reconstitute(e.getId(),e.getTrip().getId(),e.getReservationType(),
  e.getTitle(),e.getProvider(),e.getConfirmationNumber(),e.getTraveler(),e.getStartsAt(),e.getEndsAt(),e.getLocation(),e.getSourceEmailId(),e.getCreatedAt());}
}
