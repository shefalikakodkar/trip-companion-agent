package com.example.travelcompanion.agentic.model;

/** Provider-neutral conversation message, including tool-call correlation metadata. */
public record AgentMessage(String role, String content, String name, String toolCallId) {
    public AgentMessage(String role, String content) {
        this(role, content, null, null);
    }

    public static AgentMessage toolCall(String name, String toolCallId) {
        return new AgentMessage("assistant", "", name, toolCallId);
    }

    public static AgentMessage toolResult(String name, String toolCallId, String content) {
        return new AgentMessage("tool", content, name, toolCallId);
    }
}
