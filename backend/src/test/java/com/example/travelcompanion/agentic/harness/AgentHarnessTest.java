package com.example.travelcompanion.agentic.harness;

import com.example.travelcompanion.agentic.context.AssistantContextBuilder;
import com.example.travelcompanion.agentic.model.*;
import com.example.travelcompanion.agentic.prompt.AssistantPromptProvider;
import com.example.travelcompanion.agentic.tool.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AgentHarnessTest {
    @Test
    void executesToolAndContinuesUntilModelReturnsFinalAnswer() {
        UUID userId = UUID.randomUUID();
        AtomicInteger modelCalls = new AtomicInteger();
        AgentModelClient model = request -> {
            if (modelCalls.getAndIncrement() == 0) {
                return new AgentModelResponse(null,
                        List.of(new AgentToolCall("call-1", "echo", Map.of("value", "hello"))));
            }
            return new AgentModelResponse("Here is the result.", List.of());
        };
        AgentTool tool = new AgentTool() {
            @Override public String name() { return "echo"; }
            @Override public String description() { return "Echo a value"; }
            @Override public Map<String, Object> inputSchema() { return Map.of("type", "object"); }
            @Override public String execute(Map<String, Object> args, ToolExecutionContext context) {
                assertEquals(userId, context.authenticatedUserId());
                return (String) args.get("value");
            }
        };
        AssistantContextBuilder context = id -> Map.of("authenticatedUserId", id.toString());
        AssistantPromptProvider prompt = () -> "system";
        AgentHarness harness = new AgentHarness(model, context, prompt,
                new AssistantToolRegistry(List.of(tool)));

        AgentHarness.AssistantReply reply = harness.respond(userId, "run the echo tool");

        assertEquals("Here is the result.", reply.message());
        assertEquals(2, reply.modelTurns());
        assertEquals(2, modelCalls.get());
    }
}
