package com.example.travelcompanion.integration.gmail;

import java.time.Instant;

public record GmailMessageSummary(
        String id,
        String subject,
        String sender,
        Instant receivedAt,
        String snippet
) {}
