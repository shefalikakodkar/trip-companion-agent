package com.example.travelcompanion.reservation;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/trips/{tripId}/reservations")
public class ReservationController {
    private final ReservationService service;

    public ReservationController(ReservationService service) { this.service = service; }

    @GetMapping
    public List<ReservationResponse> getReservations(@PathVariable UUID tripId) {
        return service.findForTrip(tripId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@PathVariable UUID tripId,
                                      @Valid @RequestBody ReservationRequest request) {
        return service.create(tripId, request);
    }
}
