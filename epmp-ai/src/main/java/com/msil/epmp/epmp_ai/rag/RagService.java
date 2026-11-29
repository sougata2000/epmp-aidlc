package com.msil.epmp.epmp_ai.rag;

import com.msil.epmp.epmp_ai.adapter.BusinessDataAdapter;
import com.msil.epmp.epmp_ai.model.ProjectContext;
import com.msil.epmp.epmp_ai.model.RagRequest;
import com.msil.epmp.epmp_ai.model.RagResponse;
import com.msil.epmp.epmp_ai.rule.ProjectRuleService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Answers a project question from indexed documents (retrieval-augmented generation).
 *
 * <p>The prompt combines four inputs: the question, verified EPMP project data, the deterministic
 * rule result and the retrieved document chunks. Verified data and the rule result are authoritative;
 * the model must not add facts.</p>
 */
@Service
public class RagService {

    /** Number of chunks retrieved per question. */
    private static final int RETRIEVAL_TOP_K = 4;

    /** Minimum cosine similarity for a chunk to be returned. */
    private static final double RETRIEVAL_SIMILARITY_THRESHOLD = 0.50;

    /** Separator placed between chunks in the prompt context. */
    private static final String CHUNK_SEPARATOR = "\n\n---\n\n";

    /** Context text used when retrieval returns nothing, so the model knows there is no document support. */
    private static final String NO_CONTEXT_MESSAGE = "No relevant document context was retrieved.";

    private static final String EMPTY_MODEL_RESPONSE_MESSAGE = "AI model returned an empty RAG response";

    private static final String SYSTEM_INSTRUCTION = """
            You are an EPMP project assistant.
            Use only verified EPMP business data,
            deterministic rule results, and
            retrieved project-document context.
            Do not invent facts.
            Keep the response concise and factual.
            """;

    /** User prompt. Placeholders are filled in order: question, project fields, rule result, context. */
    private static final String USER_PROMPT_TEMPLATE = """
            USER QUESTION
            -------------
            %s
            VERIFIED EPMP PROJECT DATA
            --------------------------
            Project ID: %s
            Project Name: %s
            Status: %s
            Open Risks: %d
            Completion Percentage: %d%%
            RULE RESULT
            -----------
            %s
            RETRIEVED DOCUMENT CONTEXT
            --------------------------
            %s
            INSTRUCTIONS
            ------------
            Answer the user's question using only the
            verified project data, rule result and
            retrieved document context supplied above.
            Do not invent project information.
            If the requested information is not available
            in the supplied context, clearly state that
            the information is not available.
            """;

    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final BusinessDataAdapter businessDataAdapter;
    private final ProjectRuleService projectRuleService;

    /**
     * @param vectorStore         store searched for relevant chunks
     * @param chatClient          client used to call the chat model
     * @param businessDataAdapter source of verified project data
     * @param projectRuleService  deterministic project rules
     */
    public RagService(
            VectorStore vectorStore,
            ChatClient chatClient,
            BusinessDataAdapter businessDataAdapter,
            ProjectRuleService projectRuleService) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
        this.businessDataAdapter = businessDataAdapter;
        this.projectRuleService = projectRuleService;
    }

    /**
     * Answers the question using the project's documents and verified project data.
     *
     * @param request the question and the project to search within
     * @return the model's answer and the chunks that were supplied to it
     * @throws IllegalStateException if the model returns an empty answer
     */
    public RagResponse answerQuestion(RagRequest request) {
        List<Document> retrievedDocuments = searchProjectDocuments(request);
        List<String> retrievedChunks = extractNonBlankTexts(retrievedDocuments);

        // Verified data and deterministic rules come from the business API, not from the model.
        ProjectContext projectContext = businessDataAdapter.fetchProjectContext(request.projectId());
        String ruleResult = projectRuleService.evaluateAttentionLevel(projectContext);

        String documentContext = retrievedChunks.isEmpty()
                ? NO_CONTEXT_MESSAGE
                : String.join(CHUNK_SEPARATOR, retrievedChunks);

        String userPrompt = USER_PROMPT_TEMPLATE.formatted(
                request.question(),
                projectContext.projectId(),
                projectContext.projectName(),
                projectContext.status(),
                projectContext.openRisks(),
                projectContext.completionPercent(),
                ruleResult,
                documentContext
        );

        String modelOutput = chatClient
                .prompt()
                .system(SYSTEM_INSTRUCTION)
                .user(userPrompt)
                .call()
                .content();

        if (modelOutput == null || modelOutput.isBlank()) {
            throw new IllegalStateException(EMPTY_MODEL_RESPONSE_MESSAGE);
        }

        // The chunks are returned too, so the POC can show exactly what retrieval supplied.
        return new RagResponse(
                request.projectId(),
                request.question(),
                modelOutput.trim(),
                retrievedChunks
        );
    }

    /**
     * Searches the vector store, restricted to the selected project's documents.
     *
     * <p>Known defect D-01 (see {@code 01_use_case/GENAI-COVERAGE.md}): the filter is built by
     * string concatenation, so a crafted project ID can alter the filter. Replace it with a
     * parameterised filter builder before production.</p>
     *
     * @param request the question and project ID
     * @return matching documents; an empty list when none match
     */
    private List<Document> searchProjectDocuments(RagRequest request) {
        String projectFilter = DocumentIngestionService.METADATA_PROJECT_ID
                + " == '" + request.projectId() + "'";

        List<Document> searchResults = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(request.question())
                        .topK(RETRIEVAL_TOP_K)
                        .similarityThreshold(RETRIEVAL_SIMILARITY_THRESHOLD)
                        .filterExpression(projectFilter)
                        .build()
        );

        // Defensive: treat a null result as "nothing found".
        return searchResults == null ? List.of() : searchResults;
    }

    /**
     * Returns the text of each document, skipping null and blank texts.
     *
     * @param documents retrieved documents
     * @return the non-blank texts in the original order
     */
    private List<String> extractNonBlankTexts(List<Document> documents) {
        return documents.stream()
                .map(Document::getText)
                .filter(Objects::nonNull)
                .filter(text -> !text.isBlank())
                .collect(Collectors.toList());
    }
}
