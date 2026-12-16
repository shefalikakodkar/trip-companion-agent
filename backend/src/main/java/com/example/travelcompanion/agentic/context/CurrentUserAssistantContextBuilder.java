package com.example.travelcompanion.agentic.context;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class CurrentUserAssistantContextBuilder implements AssistantContextBuilder {
    @Override
    public Map<String, Object> buildFor(UUID userId) {
        // Keep the authenticated identity as server-controlled context.
        // Never accept a user/owner identifier from model-generated tool arguments.
        return Map.of("authenticatedUserId", userId.toString());
    }
}
