package com.example.travelcompanion.infrastructure.persistence.adapter;
import com.example.travelcompanion.domain.trip.*;
import com.example.travelcompanion.infrastructure.persistence.entity.TripEntity;
import com.example.travelcompanion.infrastructure.persistence.repository.SpringDataTripRepository;
import com.example.travelcompanion.user.*;
import org.springframework.stereotype.Repository;import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Repository
public class TripRepositoryAdapter implements TripRepositoryPort {
 private final SpringDataTripRepository trips; private final AppUserRepository users;
 public TripRepositoryAdapter(SpringDataTripRepository trips,AppUserRepository users){this.trips=trips;this.users=users;}
 @Override @Transactional(readOnly=true) public List<Trip> findAllByOwnerId(UUID ownerId){
  return trips.findAllByOwnerIdOrderByCreatedAtDesc(ownerId).stream().map(this::toDomain).toList();
 }
 @Override @Transactional(readOnly=true) public Optional<Trip> findByIdAndOwnerId(UUID id,UUID ownerId){
  return trips.findByIdAndOwnerId(id,ownerId).map(this::toDomain);
 }
 @Override @Transactional public Trip save(Trip trip,UUID ownerId){
  var owner=users.findById(ownerId).orElseThrow(()->new IllegalStateException("Trip owner no longer exists."));
  TripEntity saved=trips.save(new TripEntity(trip.name(),trip.destination().value(),trip.dates().startDate(),trip.dates().endDate(),owner));
  return toDomain(saved);
 }
 @Override @Transactional public List<Trip> assignUnownedTripsTo(UUID ownerId){
  var owner=users.findById(ownerId).orElseThrow(()->new IllegalStateException("Trip owner no longer exists."));
  var legacy=trips.findAllByOwnerIsNull();legacy.forEach(t->t.assignOwner(owner));trips.saveAll(legacy);
  return legacy.stream().map(this::toDomain).toList();
 }
 private Trip toDomain(TripEntity e){return Trip.reconstitute(e.getId(),e.getName(),new Destination(e.getPrimaryDestination()),e.getStartDate(),e.getEndDate(),e.getCreatedAt());}
}
