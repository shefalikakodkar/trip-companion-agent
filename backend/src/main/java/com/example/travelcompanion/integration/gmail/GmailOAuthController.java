package com.example.travelcompanion.integration.gmail;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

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
    public RedirectView callback(@RequestParam String code, @RequestParam String state, HttpSession session) {
        oauth.completeAuthorization(code, state, session);
        return new RedirectView(oauth.frontendUrl() + "?gmail=connected");
    }

    @GetMapping("/messages")
    public List<GmailMessageSummary> messages(@RequestParam UUID tripId) {
        return messages.findTravelMessages(tripId);
    }
}
