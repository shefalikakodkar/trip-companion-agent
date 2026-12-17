package com.example.travelcompanion.service.assistant;

import java.util.Map;
import java.util.UUID;

/** Builds user-scoped business context for an assistant turn. */
public interface AssistantContextService {
    Map<String, Object> buildFor(UUID userId);
}
