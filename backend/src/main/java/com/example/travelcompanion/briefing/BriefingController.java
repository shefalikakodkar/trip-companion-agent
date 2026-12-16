package com.example.travelcompanion.briefing;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/trips/{tripId}/briefings")
public class BriefingController {
    private final BriefingService service;
    public BriefingController(BriefingService service) { this.service = service; }

    @GetMapping("/latest")
    public BriefingResponse latest(@PathVariable UUID tripId) { return service.latest(tripId); }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public BriefingResponse generate(@PathVariable UUID tripId,
                                     @RequestParam(required = false) String date) {
        LocalDate briefingDate = (date == null || date.isBlank()) ? LocalDate.now() : LocalDate.parse(date);
        return service.generatePlaceholder(tripId, briefingDate);
    }
}
