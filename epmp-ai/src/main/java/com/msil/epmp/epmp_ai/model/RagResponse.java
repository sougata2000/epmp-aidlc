package com.msil.epmp.epmp_ai.model;

import java.util.List;

/**
 * Answer produced by the RAG flow.
 *
 * @param projectId       the project that was searched
 * @param question        the question as asked
 * @param answer          the model's answer; advisory, to be reviewed by a human
 * @param retrievedChunks the document chunks supplied to the model; empty when none matched.
 *                        Returned so the POC can show what retrieval supplied.
 */
public record RagResponse(
        String projectId,
        String question,
        String answer,
        List<String> retrievedChunks
) {
}
