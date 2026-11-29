package com.msil.epmp.epmp_ai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request to run an AI text operation.
 *
 * @param text      the text to process; required, not blank
 * @param operation the operation to run; required
 * @param projectId optional EPMP project ID; when present, verified project data is added to the prompt.
 *                  Nullable.
 */
public record TextImprovementRequest(
        @NotBlank
        String text,
        @NotNull
        TextOperation operation,
        String projectId
) {}
