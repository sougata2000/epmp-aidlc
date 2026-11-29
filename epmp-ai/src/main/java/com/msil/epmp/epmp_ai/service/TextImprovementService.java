package com.msil.epmp.epmp_ai.service;

import com.msil.epmp.epmp_ai.adapter.BusinessDataAdapter;
import com.msil.epmp.epmp_ai.model.ProjectContext;
import com.msil.epmp.epmp_ai.model.TextImprovementRequest;
import com.msil.epmp.epmp_ai.model.TextImprovementResponse;
import com.msil.epmp.epmp_ai.rule.ProjectRuleService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Runs AI text operations (spell check, improve, shorten, executive rewrite, summary).
 *
 * <p>When a project ID is supplied, verified project data and the deterministic rule result are
 * added to the prompt and marked authoritative, so the model does not decide business facts.</p>
 */
@Service
public class TextImprovementService {

    private static final String EMPTY_MODEL_RESPONSE_MESSAGE = "AI model returned empty response";

    /** Prompt used when no project data is involved. The text is delimited so it is treated as data. */
    private static final String TEXT_ONLY_PROMPT_TEMPLATE = """
            Process the following EPMP text.
            <text>
            %s
            </text>
            """;

    /** Prompt used when verified project data is available. Placeholders are filled in order. */
    private static final String PROJECT_PROMPT_TEMPLATE = """
            Process the following EPMP request.
            USER TEXT
            ----------
            %s
            VERIFIED PROJECT DATA
            ---------------------
            Project ID: %s
            Project Name: %s
            Status: %s
            Open Risks: %d
            Completion: %d%%
            RULE RESULT
            -----------
            %s
            Important:
            Treat the project data and rule result
            as authoritative.
            Do not invent additional project facts.
            """;

    private final ChatClient chatClient;
    private final PromptService promptService;
    private final BusinessDataAdapter businessDataAdapter;
    private final ProjectRuleService projectRuleService;

    /**
     * @param chatClient          client used to call the chat model
     * @param promptService       source of the system prompt per operation
     * @param businessDataAdapter source of verified project data
     * @param projectRuleService  deterministic project rules
     */
    public TextImprovementService(
            ChatClient chatClient,
            PromptService promptService,
            BusinessDataAdapter businessDataAdapter,
            ProjectRuleService projectRuleService) {
        this.chatClient = chatClient;
        this.promptService = promptService;
        this.businessDataAdapter = businessDataAdapter;
        this.projectRuleService = projectRuleService;
    }

    /**
     * Applies the requested operation to the text.
     *
     * <p>Flow: look up the system prompt, optionally load project data and evaluate rules,
     * build the user prompt, call the model, and reject an empty answer.</p>
     *
     * @param request the text, operation and optional project ID
     * @return the original text, the trimmed model output and the operation
     * @throws IllegalStateException if no prompt is configured or the model returns nothing
     */
    public TextImprovementResponse improveText(TextImprovementRequest request) {
        String systemInstruction = promptService.fetchInstruction(request.operation());

        ProjectContext projectContext = null;
        String ruleResult = null;

        boolean hasProjectId = request.projectId() != null && !request.projectId().isBlank();
        if (hasProjectId) {
            projectContext = businessDataAdapter.fetchProjectContext(request.projectId());
            ruleResult = projectRuleService.evaluateAttentionLevel(projectContext);
        }

        String userPrompt = buildUserPrompt(request, projectContext, ruleResult);

        String modelOutput = chatClient
                .prompt()
                .system(systemInstruction)
                .user(userPrompt)
                .call()
                .content();

        if (modelOutput == null || modelOutput.isBlank()) {
            throw new IllegalStateException(EMPTY_MODEL_RESPONSE_MESSAGE);
        }

        return new TextImprovementResponse(
                request.text(),
                modelOutput.trim(),
                request.operation()
        );
    }

    /**
     * Builds the user prompt, with or without verified project data.
     *
     * @param request        the incoming request
     * @param projectContext verified project data; null when the request has no project ID
     * @param ruleResult     deterministic rule result; null when {@code projectContext} is null
     * @return the prompt text sent to the model
     */
    private String buildUserPrompt(
            TextImprovementRequest request,
            ProjectContext projectContext,
            String ruleResult) {
        if (projectContext == null) {
            return TEXT_ONLY_PROMPT_TEMPLATE.formatted(request.text());
        }

        return PROJECT_PROMPT_TEMPLATE.formatted(
                request.text(),
                projectContext.projectId(),
                projectContext.projectName(),
                projectContext.status(),
                projectContext.openRisks(),
                projectContext.completionPercent(),
                ruleResult
        );
    }
}
