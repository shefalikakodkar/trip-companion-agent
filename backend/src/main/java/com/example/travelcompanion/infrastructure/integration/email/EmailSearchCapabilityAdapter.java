package com.example.travelcompanion.infrastructure.integration.email;

import com.example.travelcompanion.integration.email.EmailConnectionService;
import com.example.travelcompanion.integration.email.EmailMessage;
import com.example.travelcompanion.service.integration.EmailSearchCapability;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.stream.Collectors;

/** Bridges the agent-facing capability port to the existing provider-neutral email workflow. */
@Component
public class EmailSearchCapabilityAdapter implements EmailSearchCapability {
    private final EmailConnectionService emailConnections;

    public EmailSearchCapabilityAdapter(EmailConnectionService emailConnections) {
        this.emailConnections = emailConnections;
    }

    @Override
    public String search(UUID authenticatedUserId, String destination) {
        return emailConnections.findMessagesForUser(authenticatedUserId, destination).stream()
                .map(this::format)
                .collect(Collectors.joining("\n\n"));
    }

    private String format(EmailMessage message) {
        return """
                Subject: %s
                From: %s
                Received: %s
                Message ID: %s
                Snippet: %s
                """.formatted(
                value(message.subject()), value(message.sender()),
                message.receivedAt() == null ? "Unknown" : message.receivedAt().toString(),
                value(message.providerMessageId()), value(message.snippet()));
    }

    private String value(String value) {
        return value == null || value.isBlank() ? "Not provided" : value;
    }
}
