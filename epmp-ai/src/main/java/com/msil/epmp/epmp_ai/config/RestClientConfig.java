package com.msil.epmp.epmp_ai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configures the HTTP client used to call the EPMP business API.
 */
@Configuration
public class RestClientConfig {

    /**
     * Builds the {@link RestClient} for the EPMP business API.
     *
     * <p>The base URL is read from {@code epmp.business-api.base-url}. The default
     * points at this service itself because the business API is a dummy
     * stand-in ({@code DummyProjectController}) in the POC. Change: the URL was
     * hard-coded; it is now configurable (standard SC-08).</p>
     *
     * @param businessApiBaseUrl base URL of the EPMP business API
     * @return a client with the base URL applied
     */
    @Bean
    public RestClient restClient(
            @Value("${epmp.business-api.base-url:http://localhost:8080}") String businessApiBaseUrl) {
        return RestClient
                .builder()
                .baseUrl(businessApiBaseUrl)
                .build();
    }
}
