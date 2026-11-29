package com.msil.epmp.epmp_ai.model;

/**
 * Result of an AI text operation.
 *
 * @param originalText the text as submitted
 * @param improvedText the model's output, trimmed; advisory until a human approves it
 * @param operation    the operation that was run
 */
public record TextImprovementResponse(
        String originalText,
        String improvedText,
        TextOperation operation
) {}
