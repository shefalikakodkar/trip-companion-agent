package com.example.travelcompanion.agent;

import org.springframework.stereotype.Service;

/**
 * Extension point for the custom agent loop.
 * Next iteration: connect the OpenAI Responses API, expose an allow-listed tool registry,
 * execute tools server-side, and return tool outputs using their original call IDs.
 */
@Service
public class TravelAgentService {
    public String status() {
        return "Agent orchestration is not connected yet. Trip and reservation APIs are available.";
    }
}
