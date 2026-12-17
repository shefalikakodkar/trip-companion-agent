package com.example.travelcompanion.agentic.model;

public class UnavailableAgentModelClient implements AgentModelClient {
    @Override
    public AgentModelResponse complete(AgentModelRequest request) {
        throw new AgentModelUnavailableException(
                "No LLM provider is configured. Configure an AgentModelClient implementation before using chat.");
    }
}
