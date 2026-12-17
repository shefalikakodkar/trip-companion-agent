package com.example.travelcompanion.agentic.tool;

import java.util.Map;

public interface AgentTool {
    String name();
    String description();
    Map<String, Object> inputSchema();
    String execute(Map<String, Object> arguments, ToolExecutionContext context);
}
