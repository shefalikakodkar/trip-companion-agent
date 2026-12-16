package com.example.travelcompanion.agentic.model;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class AgentModelConfiguration {
    @Bean
    @ConditionalOnMissingBean(AgentModelClient.class)
    AgentModelClient unavailableAgentModelClient() {
        return new UnavailableAgentModelClient();
    }
}
