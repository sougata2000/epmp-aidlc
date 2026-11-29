package com.msil.epmp.epmp_ai.controller;

import com.msil.epmp.epmp_ai.model.ProjectContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Stand-in for the EPMP business API in the POC.
 *
 * <p>Returns the same fixed project data for every project ID. Remove it once
 * the real EPMP API is integrated through {@code BusinessDataAdapter}.</p>
 */
@RestController
@RequestMapping("/api/v1/dummy/projects")
public class DummyProjectController {

    private static final String DUMMY_PROJECT_NAME = "Digital Transformation Program";
    private static final String DUMMY_PROJECT_STATUS = "DELAYED";
    private static final int DUMMY_OPEN_RISKS = 3;
    private static final int DUMMY_COMPLETION_PERCENT = 65;

    /**
     * Returns fixed project data for the requested ID.
     *
     * @param projectId the project identifier echoed back in the response
     * @return a project context with fixed dummy values
     */
    @GetMapping("/{projectId}")
    public ProjectContext fetchDummyProject(@PathVariable String projectId) {
        return new ProjectContext(
                projectId,
                DUMMY_PROJECT_NAME,
                DUMMY_PROJECT_STATUS,
                DUMMY_OPEN_RISKS,
                DUMMY_COMPLETION_PERCENT
        );
    }
}
