package com.msil.epmp.epmp_ai.service;

import com.msil.epmp.epmp_ai.config.PromptProperties;
import com.msil.epmp.epmp_ai.model.TextOperation;
import org.springframework.stereotype.Service;

/**
 * Looks up the configured system prompt for a text operation.
 */
@Service
public class PromptService {

    private final PromptProperties promptProperties;

    /**
     * @param promptProperties prompts bound from {@code config.yml}
     */
    public PromptService(PromptProperties promptProperties) {
        this.promptProperties = promptProperties;
    }

    /**
     * Returns the system prompt for an operation.
     *
     * <p>Fails fast when the prompt is missing so a configuration error is not
     * hidden behind a model call with no instructions.</p>
     *
     * @param operation the text operation
     * @return the configured prompt text; never blank
     * @throws IllegalStateException if no prompt is configured for the operation
     */
    public String fetchInstruction(TextOperation operation) {
        return fetchInstruction(operation.name());
    }

    public String fetchInstruction(String operation) {
        String promptText = promptProperties
                .getPrompts()
                .get(operation);

        if (promptText == null || promptText.isBlank()) {
            throw new IllegalStateException(
                    "Prompt not configured for operation: " + operation
            );
        }
        return promptText;
    }
}
