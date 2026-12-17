package com.example.travelcompanion.agentic.context;

import java.util.Map;
import java.util.UUID;

/** Builds only the request-relevant, authorized context supplied to the model. */
public interface AssistantContextBuilder {
    Map<String, Object> buildFor(UUID userId);
}
