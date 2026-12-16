package com.example.travelcompanion.integration.email.provider.google;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.email.providers.google")
public class GoogleEmailProperties {
    private String clientId = "";
    private String clientSecret = "";
    private String redirectUri = "http://localhost:8080/api/integrations/email/google/callback";
    private String loginRedirectUri = "http://localhost:8080/login/oauth2/code/google";

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public String getClientSecret() { return clientSecret; }
    public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
    public String getRedirectUri() { return redirectUri; }
    public void setRedirectUri(String redirectUri) { this.redirectUri = redirectUri; }
    public String getLoginRedirectUri() { return loginRedirectUri; }
    public void setLoginRedirectUri(String loginRedirectUri) { this.loginRedirectUri = loginRedirectUri; }
}