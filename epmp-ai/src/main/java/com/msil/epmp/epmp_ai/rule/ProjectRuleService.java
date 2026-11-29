package com.msil.epmp.epmp_ai.rule;

import com.msil.epmp.epmp_ai.model.ProjectContext;
import org.springframework.stereotype.Service;

/**
 * Deterministic business rules for project health.
 *
 * <p>The model never decides these outcomes (see
 * {@code 00_global/AI-GUARDRAIL-STANDARDS.md}); prompts receive the result as authoritative data.</p>
 */
@Service
public class ProjectRuleService {

    /** Project status that, combined with enough open risks, needs the most attention. */
    private static final String DELAYED_STATUS = "DELAYED";

    /** Open risks at or above this count, on a delayed project, give {@link #HIGH_ATTENTION}. */
    private static final int HIGH_ATTENTION_OPEN_RISKS = 3;

    /** Open risks at or above this count give {@link #MEDIUM_ATTENTION}. */
    private static final int MEDIUM_ATTENTION_OPEN_RISKS = 2;

    public static final String HIGH_ATTENTION = "HIGH_ATTENTION";
    public static final String MEDIUM_ATTENTION = "MEDIUM_ATTENTION";
    public static final String NORMAL = "NORMAL";

    /**
     * Classifies how much attention a project needs.
     *
     * <p>Rules, checked in order:
     * <ol>
     *   <li>Status is DELAYED (case-insensitive) and open risks {@code >= 3}: {@code HIGH_ATTENTION}</li>
     *   <li>Open risks {@code >= 2}: {@code MEDIUM_ATTENTION}</li>
     *   <li>Otherwise: {@code NORMAL}</li>
     * </ol>
     * The thresholds are POC values and not yet approved by the business (TBC).</p>
     *
     * @param projectContext verified project data; must not be null
     * @return one of {@link #HIGH_ATTENTION}, {@link #MEDIUM_ATTENTION} or {@link #NORMAL}
     */
    public String evaluateAttentionLevel(ProjectContext projectContext) {
        boolean isDelayed = DELAYED_STATUS.equalsIgnoreCase(projectContext.status());

        if (isDelayed && projectContext.openRisks() >= HIGH_ATTENTION_OPEN_RISKS) {
            return HIGH_ATTENTION;
        }
        if (projectContext.openRisks() >= MEDIUM_ATTENTION_OPEN_RISKS) {
            return MEDIUM_ATTENTION;
        }
        return NORMAL;
    }
}
