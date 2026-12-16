package com.example.travelcompanion.integration.email;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/integrations/email")
public class EmailIntegrationController {
    private final EmailConnectionService connections;
    private final String frontendUrl;

    public EmailIntegrationController(EmailConnectionService connections, EmailIntegrationProperties properties) {
        this.connections = connections;
        String configuredUrl = properties.getFrontendUrl();
        this.frontendUrl = configuredUrl.endsWith("/") ? configuredUrl : configuredUrl + "/";
    }

    @GetMapping("/status")
    public Map<String, Object> status() { return connections.status(); }

    @GetMapping("/{provider}/authorize")
    public Map<String, String> authorize(@PathVariable String provider, HttpSession session) {
        return Map.of("authorizationUrl", connections.authorizationUri(provider, session).toString());
    }

    @GetMapping("/{provider}/callback")
    public ResponseEntity<Void> callback(@PathVariable String provider,
            @RequestParam(required = false) String code, @RequestParam(required = false) String state,
            @RequestParam(required = false) String error, HttpSession session) {
        if (error != null) return redirect("email=error");
        if (code == null || state == null) return ResponseEntity.badRequest().build();
        connections.completeAuthorization(provider, code, state, session);
        return redirect("email=connected");
    }

    @GetMapping("/messages")
    public List<EmailMessage> messages(@RequestParam UUID tripId) {
        return connections.findTravelMessages(tripId);
    }

    private ResponseEntity<Void> redirect(String query) {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(frontendUrl + "?" + query)).build();
    }
}
