package com.example.travelcompanion.trip;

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

    public List<Trip> findAll() {
        return repository.findAllByOwnerIdOrderByCreatedAtDesc(currentUser.requireCurrentUser().getId());
    }

    public Trip findById(UUID id) {
        return repository.findByIdAndOwnerId(id, currentUser.requireCurrentUser().getId())
                .orElseThrow(() -> new TripNotFoundException(id));
    }

    @Transactional
    public Trip create(TripRequest request) {
        if (request.startDate() != null && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("Trip end date must be on or after its start date.");
        }
        return repository.save(new Trip(request.name(), request.primaryDestination(),
                request.startDate(), request.endDate(), currentUser.requireCurrentUser()));
    }
}