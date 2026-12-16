package com.example.travelcompanion.reservation;
import com.example.travelcompanion.domain.reservation.*;
import com.example.travelcompanion.trip.TripService;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class ReservationService {
 private final ReservationRepositoryPort repository;private final TripService trips;
 public ReservationService(ReservationRepositoryPort repository,TripService trips){this.repository=repository;this.trips=trips;}
 @Transactional(readOnly=true) public List<ReservationResponse> findForTrip(UUID id){trips.requireOwnedTrip(id);return repository.findByTripId(id).stream().map(ReservationResponse::from).toList();}
 @Transactional public ReservationResponse create(UUID id,ReservationRequest r){trips.requireOwnedTrip(id);Reservation created=Reservation.book(id,r.reservationType(),r.title(),r.provider(),r.confirmationNumber(),r.traveler(),r.startsAt(),r.endsAt(),r.location(),r.sourceEmailId());return ReservationResponse.from(repository.save(created));}
}
