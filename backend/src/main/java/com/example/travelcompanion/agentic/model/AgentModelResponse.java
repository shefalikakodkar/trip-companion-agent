package com.example.travelcompanion.agentic.model;

import java.util.List;

public record AgentModelResponse(String text, List<AgentToolCall> toolCalls) {
    public AgentModelResponse {
        toolCalls = toolCalls == null ? List.of() : List.copyOf(toolCalls);
    }

    public boolean hasToolCalls() {
        return !toolCalls.isEmpty();
    }
}
