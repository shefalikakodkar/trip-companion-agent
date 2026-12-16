package com.example.travelcompanion.agentic.harness;

import com.example.travelcompanion.agentic.context.AssistantContextBuilder;
import com.example.travelcompanion.agentic.model.*;
import com.example.travelcompanion.agentic.prompt.AssistantPromptProvider;
import com.example.travelcompanion.agentic.tool.AssistantToolRegistry;
import com.example.travelcompanion.agentic.tool.ToolExecutionContext;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Owns the bounded model/tool loop. It coordinates capabilities but contains
 * no travel business rules and never accesses infrastructure directly.
 */
@Service
public class AgentHarness {
    private static final int MAX_MODEL_TURNS = 5;
    private static final int MAX_TOOL_CALLS = 10;

    private final AgentModelClient modelClient;
    private final AssistantContextBuilder contextBuilder;
    private final AssistantPromptProvider promptProvider;
    private final AssistantToolRegistry toolRegistry;

    public AgentHarness(AgentModelClient modelClient,
                        AssistantContextBuilder contextBuilder,
                        AssistantPromptProvider promptProvider,
                        AssistantToolRegistry toolRegistry) {
        this.modelClient = modelClient;
        this.contextBuilder = contextBuilder;
        this.promptProvider = promptProvider;
        this.toolRegistry = toolRegistry;
    }

    public AssistantReply respond(UUID authenticatedUserId, String userMessage) {
        Map<String, Object> context = contextBuilder.buildFor(authenticatedUserId);
        List<AgentMessage> messages = new ArrayList<>();
        messages.add(new AgentMessage("user", userMessage));

        int toolCallCount = 0;
        for (int turn = 0; turn < MAX_MODEL_TURNS; turn++) {
            AgentModelResponse response = modelClient.complete(new AgentModelRequest(
                    promptProvider.systemPrompt(), messages, toolRegistry.definitions(), context));

            if (!response.hasToolCalls()) {
                return new AssistantReply(response.text(), turn + 1);
            }

            for (AgentToolCall call : response.toolCalls()) {
                if (++toolCallCount > MAX_TOOL_CALLS) {
                    throw new IllegalStateException("The assistant reached its maximum tool-call limit.");
                }
                String result = toolRegistry.execute(call.name(), call.arguments(),
                        new ToolExecutionContext(authenticatedUserId));
                messages.add(AgentMessage.toolCall(call.name(), call.id()));
                messages.add(AgentMessage.toolResult(call.name(), call.id(), result));
            }
        }
        throw new IllegalStateException("The assistant reached its maximum tool/model turn limit.");
    }

    public record AssistantReply(String message, int modelTurns) {
    }
}
