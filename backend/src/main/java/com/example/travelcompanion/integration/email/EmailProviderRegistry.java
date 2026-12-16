package com.example.travelcompanion.integration.email;

import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class EmailProviderRegistry {
    private final Map<EmailProviderType, EmailProvider> providers;

    public EmailProviderRegistry(List<EmailProvider> providerImplementations) {
        Map<EmailProviderType, EmailProvider> registry = new EnumMap<>(EmailProviderType.class);
        for (EmailProvider provider : providerImplementations) {
            EmailProvider previous = registry.put(provider.getType(), provider);
            if (previous != null) {
                throw new IllegalStateException("Multiple email providers registered for " + provider.getType());
            }
        }
        this.providers = Map.copyOf(registry);
    }

    public EmailProvider get(EmailProviderType type) {
        EmailProvider provider = providers.get(type);
        if (provider == null) {
            throw new IllegalArgumentException("Unsupported email provider: " + type);
        }
        return provider;
    }
}
