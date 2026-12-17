package com.example.travelcompanion.presentation.assistant;

import com.example.travelcompanion.agentic.harness.AgentHarness;
import com.example.travelcompanion.agentic.model.AgentModelUnavailableException;
import com.example.travelcompanion.user.CurrentUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {
    private final AgentHarness harness;
    private final CurrentUserService currentUser;

    public AssistantController(AgentHarness harness, CurrentUserService currentUser) {
        this.harness = harness;
        this.currentUser = currentUser;
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@Valid @RequestBody ChatRequest request) {
        try {
            var user = currentUser.requireCurrentUser();
            var reply = harness.respond(user.getId(), request.message().trim());
            return ResponseEntity.ok(new ChatResponse(reply.message(), reply.modelTurns()));
        } catch (AgentModelUnavailableException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", exception.getMessage()));
        }
    }

    public record ChatRequest(@NotBlank String message) {
    }

    public record ChatResponse(String message, int modelTurns) {
    }
}
