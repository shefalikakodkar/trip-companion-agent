package com.example.travelcompanion.agentic.context;

import com.example.travelcompanion.service.assistant.AssistantContextService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class CurrentUserAssistantContextBuilder implements AssistantContextBuilder {
    private final AssistantContextService contextService;

    public CurrentUserAssistantContextBuilder(AssistantContextService contextService) {
        this.contextService = contextService;
    }

    @Override
    public Map<String, Object> buildFor(UUID userId) {
        // The service scopes all context queries to the authenticated user.
        return contextService.buildFor(userId);
    }
}
