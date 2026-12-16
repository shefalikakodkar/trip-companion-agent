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
    public Trip requireOwnedTrip(UUID id) {
        return repository.findByIdAndOwnerId(id, currentUser.requireCurrentUser().getId())
                .orElseThrow(() -> new TripNotFoundException(id));
    }

    @Transactional
    public TripResponse create(TripRequest request) {
        if (request.startDate() != null && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("Trip end date must be on or after its start date.");
        }
        Trip saved = repository.save(new Trip(request.name(), request.primaryDestination(),
                request.startDate(), request.endDate(), currentUser.requireCurrentUser()));
        return TripResponse.from(saved);
    }
}
