package com.example.travelcompanion.agentic.tool;

import java.util.Map;

public record ConfiguredAgentTool(String name, String description, Map<String, Object> inputSchema,
                                  ToolAction action) implements AgentTool {
    @Override
    public String execute(Map<String, Object> arguments, ToolExecutionContext context) {
        return action.execute(arguments, context);
    }

    @FunctionalInterface
    public interface ToolAction {
        String execute(Map<String, Object> arguments, ToolExecutionContext context);
    }
}
