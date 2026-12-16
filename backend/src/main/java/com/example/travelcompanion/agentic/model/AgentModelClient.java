package com.example.travelcompanion.agentic.model;

/**
 * Provider-neutral boundary to an LLM. Implementations own provider SDKs,
 * credentials, retries, structured output and streaming concerns.
 */
public interface AgentModelClient {
    AgentModelResponse complete(AgentModelRequest request);
}
