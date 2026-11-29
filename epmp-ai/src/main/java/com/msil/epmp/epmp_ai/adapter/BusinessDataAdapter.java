package com.msil.epmp.epmp_ai.adapter;

import com.msil.epmp.epmp_ai.model.ProjectContext;

/**
 * Port to the EPMP business data.
 *
 * <p>Services depend on this interface, not on a concrete client, so the dummy
 * stand-in can be replaced by the real EPMP API without changing service code.</p>
 */
public interface BusinessDataAdapter {

    /**
     * Fetches the verified project data used as authoritative input for prompts and rules.
     *
     * @param projectId the EPMP project identifier, for example {@code PRJ-1001}
     * @return the project context; the implementation decides how a missing project is reported
     */
    ProjectContext fetchProjectContext(String projectId);
}
