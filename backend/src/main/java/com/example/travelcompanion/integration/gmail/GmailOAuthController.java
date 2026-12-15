package com.example.travelcompanion.integration.gmail;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/integrations/gmail")
public class GmailOAuthController {
    private final GmailOAuthService oauth;
    private final GmailMessageService messages;

    public GmailOAuthController(GmailOAuthService oauth, GmailMessageService messages) {
        this.oauth = oauth;
        this.messages = messages;
    }

    @GetMapping("/status")
    public Map<String, Object> status() { return oauth.status(); }

    @GetMapping("/authorize")
    public Map<String, String> authorize(HttpSession session) {
        return Map.of("authorizationUrl", oauth.authorizationUri(session).toString());
    }

    @GetMapping("/callback")
    public ResponseEntity<Void> callback(@RequestParam(required = false) String code,
                                         @RequestParam(required = false) String state,
                                         @RequestParam(required = false) String error,
                                         HttpSession session) {
        if (error != null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(oauth.frontendUrl() + "?gmail=error")).build();
        }
        if (code == null || state == null) {
            return ResponseEntity.badRequest().build();
        }
        oauth.completeAuthorization(code, state, session);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(oauth.frontendUrl() + "?gmail=connected")).build();
    }

    @GetMapping("/messages")
    public List<GmailMessageSummary> messages(@RequestParam UUID tripId) {
        return messages.findTravelMessages(tripId);
    }
}
