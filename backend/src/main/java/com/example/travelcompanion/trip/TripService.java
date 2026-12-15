package com.example.travelcompanion.trip;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class TripService {
    private final TripRepository repository;

    public TripService(TripRepository repository) { this.repository = repository; }

    public List<Trip> findAll() { return repository.findAll(); }

    public Trip findById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new TripNotFoundException(id));
    }

    @Transactional
    public Trip create(TripRequest request) {
        if (request.startDate() != null && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("Trip end date must be on or after its start date.");
        }
        return repository.save(new Trip(request.name(), request.primaryDestination(),
                request.startDate(), request.endDate()));
    }
}
