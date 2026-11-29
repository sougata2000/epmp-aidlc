package com.msil.epmp.epmp_ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the Spring AI beans shared by the GenAI services.
 *
 * <p>Model access goes only through {@link ChatClient}, so the underlying
 * provider (Ollama today) can change through configuration without touching
 * service code.</p>
 */
@Configuration
public class AiConfig {

    /**
     * Builds the single {@link ChatClient} used by all services.
     *
     * @param chatClientBuilder builder pre-configured by Spring AI auto-configuration
     * @return the chat client bound to the configured chat model
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
        return chatClientBuilder.build();
    }
}
