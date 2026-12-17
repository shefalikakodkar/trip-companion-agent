package com.example.travelcompanion.agentic.tool;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AssistantToolRegistry {
    private final Map<String, AgentTool> tools;

    public AssistantToolRegistry(List<AgentTool> tools) {
        this.tools = tools.stream().collect(Collectors.toUnmodifiableMap(AgentTool::name, Function.identity()));
    }

    public List<Map<String, Object>> definitions() {
        return tools.values().stream()
                .map(tool -> Map.<String, Object>of(
                        "name", tool.name(),
                        "description", tool.description(),
                        "inputSchema", tool.inputSchema()))
                .toList();
    }

    public String execute(String name, Map<String, Object> arguments, ToolExecutionContext context) {
        AgentTool tool = tools.get(name);
        if (tool == null) {
            throw new IllegalArgumentException("The model requested an unregistered tool: " + name);
        }
        return tool.execute(arguments, context);
    }
}
