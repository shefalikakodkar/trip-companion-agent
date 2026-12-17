package com.example.travelcompanion.agentic.model;

import java.util.List;
import java.util.Map;

public record AgentModelRequest(
        String systemPrompt,
        List<AgentMessage> messages,
        List<Map<String, Object>> tools,
        Map<String, Object> context) {
    public AgentModelRequest {
        messages = List.copyOf(messages);
        tools = List.copyOf(tools);
        context = Map.copyOf(context);
    }
}
