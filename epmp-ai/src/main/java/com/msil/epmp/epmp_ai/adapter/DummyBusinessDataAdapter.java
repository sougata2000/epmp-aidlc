package com.msil.epmp.epmp_ai.adapter;

import com.msil.epmp.epmp_ai.model.ProjectContext;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * POC implementation of {@link BusinessDataAdapter}.
 *
 * <p>Calls the dummy project endpoint exposed by this same service
 * ({@code DummyProjectController}). Replace it with an adapter for the real EPMP
 * business API before production.</p>
 */
@Component
public class DummyBusinessDataAdapter implements BusinessDataAdapter {

    /** Path of the dummy project endpoint; {@code {projectId}} is expanded by the client. */
    private static final String DUMMY_PROJECT_PATH = "/api/v1/dummy/projects/{projectId}";

    private final RestClient restClient;

    /**
     * @param restClient client configured with the business API base URL
     */
    public DummyBusinessDataAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * {@inheritDoc}
     *
     * <p>HTTP failures surface as Spring {@code RestClientException}s and are
     * translated by {@code GlobalExceptionHandler}.</p>
     */
    @Override
    public ProjectContext fetchProjectContext(String projectId) {
        return restClient
                .get()
                .uri(DUMMY_PROJECT_PATH, projectId)
                .retrieve()
                .body(ProjectContext.class);
    }
}
