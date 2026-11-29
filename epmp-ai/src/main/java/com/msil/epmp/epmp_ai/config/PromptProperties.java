package com.msil.epmp.epmp_ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Holds the system prompts, bound from {@code epmp.ai.prompts} in {@code config.yml}.
 *
 * <p>Keys identify the text and project planning operations. Keeping
 * prompts in configuration lets them be versioned and reviewed without a code
 * change.</p>
 */
@Component
@ConfigurationProperties(prefix = "epmp.ai")
public class PromptProperties {

    /** System prompt text keyed by operation name. Never null; empty when nothing is configured. */
    private Map<String, String> prompts = new HashMap<>();

    /**
     * @return the system prompts keyed by operation name
     */
    public Map<String, String> getPrompts() {
        return prompts;
    }

    /**
     * Used by Spring configuration binding.
     *
     * @param prompts the system prompts keyed by operation name
     */
    public void setPrompts(Map<String, String> prompts) {
        this.prompts = prompts;
    }
}
