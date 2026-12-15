package com.example.travelcompanion.trip;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/trips")
public class TripController {
    private final TripService service;

    public TripController(TripService service) { this.service = service; }

    @GetMapping
    public List<Trip> getTrips() { return service.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Trip createTrip(@Valid @RequestBody TripRequest request) {
        return service.create(request);
    }

    @GetMapping("/{tripId}")
    public Trip getTrip(@PathVariable UUID tripId) { return service.findById(tripId); }
}
