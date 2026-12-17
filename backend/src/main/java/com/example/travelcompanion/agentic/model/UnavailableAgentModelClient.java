package com.example.travelcompanion.agentic.model;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(AgentModelClient.class)
public class UnavailableAgentModelClient implements AgentModelClient {
    @Override
    public AgentModelResponse complete(AgentModelRequest request) {
        throw new AgentModelUnavailableException(
                "No LLM provider is configured. Configure an AgentModelClient implementation before using chat.");
    }
}
