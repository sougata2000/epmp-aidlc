package com.msil.epmp.epmp_ai.model;

/**
 * Verified project data from the EPMP business API.
 *
 * @param projectId         project identifier, for example {@code PRJ-1001}
 * @param projectName       display name of the project
 * @param status            project status such as {@code DELAYED}
 * @param openRisks         number of open risks; zero or more
 * @param completionPercent completion percentage, 0 to 100
 */
public record ProjectContext(
        String projectId,
        String projectName,
        String status,
        int openRisks,
        int completionPercent
) {
}
