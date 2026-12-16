package com.example.travelcompanion.trip;

import com.example.travelcompanion.domain.trip.Destination;
import com.example.travelcompanion.domain.trip.Trip;
import com.example.travelcompanion.user.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class TripService {
    private final TripRepository repository;
    private final CurrentUserService currentUser;

    public TripService(TripRepository repository, CurrentUserService currentUser) {
        this.repository = repository; this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<TripResponse> findAll() {
        return repository.findAllByOwnerIdOrderByCreatedAtDesc(currentUser.requireCurrentUser().getId())
                .stream().map(TripResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TripResponse findById(UUID id) {
        return TripResponse.from(requireOwnedTrip(id));
    }

    @Transactional(readOnly = true)
    public com.example.travelcompanion.trip.Trip requireOwnedTrip(UUID id) {
        return repository.findByIdAndOwnerId(id, currentUser.requireCurrentUser().getId())
                .orElseThrow(() -> new TripNotFoundException(id));
    }

    @Transactional
    public TripResponse create(TripRequest request) {
        Trip plannedTrip = Trip.plan(request.name(), new Destination(request.primaryDestination()),
                request.startDate(), request.endDate());
        var saved = repository.save(TripDomainMapper.toNewEntity(plannedTrip, currentUser.requireCurrentUser()));
        return TripResponse.from(TripDomainMapper.toDomain(saved));
    }
}
