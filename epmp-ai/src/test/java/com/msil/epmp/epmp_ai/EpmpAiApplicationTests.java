package com.msil.epmp.epmp_ai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: the Spring context starts with the full configuration.
 * Needs a reachable PostgreSQL with pgvector and the configured model endpoint.
 */
@SpringBootTest
class EpmpAiApplicationTests {

	/** Fails if any bean, property binding or Flyway migration is misconfigured. */
	@Test
	void contextLoads() {
	}

}
