package com.example.travelcompanion.integration.email;

import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.util.List;

/** Provider extension point. Implementations translate this stable contract to provider APIs. */
public interface EmailProvider {
    /** Stable, lowercase identifier such as "google" or "microsoft". */
    String providerId();
    URI createAuthorizationUri(HttpSession session);
    ProviderAuthorizationResult exchangeAuthorizationCode(String authorizationCode, String state, HttpSession session);
    List<EmailMessage> searchMessages(String refreshToken, EmailSearchCriteria criteria);
}
