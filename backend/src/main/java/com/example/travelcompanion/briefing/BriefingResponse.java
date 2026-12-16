package com.example.travelcompanion.briefing;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record BriefingResponse(
        UUID id,
        LocalDate briefingDate,
        String content,
        String status,
        Instant generatedAt
) {
    public static BriefingResponse from(Briefing briefing) {
        return new BriefingResponse(briefing.getId(), briefing.getBriefingDate(),
                briefing.getContent(), briefing.getStatus(), briefing.getGeneratedAt());
    }
}
