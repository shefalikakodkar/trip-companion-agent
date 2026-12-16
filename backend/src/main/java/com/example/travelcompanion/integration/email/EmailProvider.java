package com.example.travelcompanion.integration.email;

import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.util.List;

/**
 * Extension point for email providers.
 *
 * A new provider implements this contract and is discovered by Spring; consumers
 * depend on this interface rather than provider-specific SDKs or query syntax.
 */
public interface EmailProvider {
    EmailProviderType getType();

    URI createAuthorizationUri(HttpSession session);

    ProviderAuthorizationResult exchangeAuthorizationCode(
            String authorizationCode, String state, HttpSession session);

    List<EmailMessage> searchMessages(
            String refreshToken, EmailSearchCriteria criteria);
}
