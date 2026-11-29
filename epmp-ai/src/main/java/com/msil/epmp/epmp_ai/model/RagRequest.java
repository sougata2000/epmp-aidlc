package com.msil.epmp.epmp_ai.model;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to answer a question from a project's indexed documents.
 *
 * @param question  the user's question; required, not blank
 * @param projectId the project whose documents are searched; required, not blank
 */
public record RagRequest(
        @NotBlank
        String question,
        @NotBlank
        String projectId
) {
}
