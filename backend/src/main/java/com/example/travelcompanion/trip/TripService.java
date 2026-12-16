package com.example.travelcompanion.trip;
import com.example.travelcompanion.domain.trip.*;
import com.example.travelcompanion.user.CurrentUserService;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class TripService {
 private final TripRepositoryPort repository;private final CurrentUserService currentUser;
 public TripService(TripRepositoryPort repository,CurrentUserService currentUser){this.repository=repository;this.currentUser=currentUser;}
 @Transactional(readOnly=true) public List<TripResponse> findAll(){return repository.findAllByOwnerId(currentUser.requireCurrentUser().getId()).stream().map(TripResponse::from).toList();}
 @Transactional(readOnly=true) public TripResponse findById(UUID id){return TripResponse.from(requireOwnedTrip(id));}
 @Transactional(readOnly=true) public com.example.travelcompanion.domain.trip.Trip requireOwnedTrip(UUID id){return repository.findByIdAndOwnerId(id,currentUser.requireCurrentUser().getId()).orElseThrow(()->new TripNotFoundException(id));}
 @Transactional public TripResponse create(TripRequest request){Trip planned=Trip.plan(request.name(),new Destination(request.primaryDestination()),request.startDate(),request.endDate());return TripResponse.from(repository.save(planned,currentUser.requireCurrentUser().getId()));}
}
