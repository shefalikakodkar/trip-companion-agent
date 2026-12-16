package com.example.travelcompanion.integration.email;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Application-level email integration settings shared by all providers. */
@Component
@ConfigurationProperties(prefix = "app.email")
public class EmailIntegrationProperties {
    private String frontendUrl = "http://localhost:5173/";
    private String tokenEncryptionKey = "";

    public String getFrontendUrl() { return frontendUrl; }
    public void setFrontendUrl(String frontendUrl) { this.frontendUrl = frontendUrl; }
    public String getTokenEncryptionKey() { return tokenEncryptionKey; }
    public void setTokenEncryptionKey(String tokenEncryptionKey) { this.tokenEncryptionKey = tokenEncryptionKey; }
}
