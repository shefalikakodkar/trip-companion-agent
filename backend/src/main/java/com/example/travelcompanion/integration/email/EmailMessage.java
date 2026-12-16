package com.example.travelcompanion.integration.email;

import java.time.Instant;

/** Provider-neutral representation of an email message. */
public record EmailMessage(
        String providerMessageId,
        String subject,
        String sender,
        Instant receivedAt,
        String snippet
) {}
