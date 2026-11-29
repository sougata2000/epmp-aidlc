package com.msil.epmp.epmp_ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the EPMP GenAI service ({@code epmp-ai}).
 *
 * <p>Starts the Spring context that exposes the text-improvement and
 * knowledge (RAG) REST endpoints.</p>
 *
 * <p>Example calls (local run on port 8080):</p>
 * <pre>
 * curl -X POST http://localhost:8080/api/v1/ai/text/process \
 *   -H "Content-Type: application/json" \
 *   -d '{"text": "The project have been delayed because resource are not available.",
 *        "operation": "IMPROVE"}'
 *
 * curl -X POST http://localhost:8080/api/v1/ai/text/process \
 *   -H "Content-Type: application/json" \
 *   -d '{"text": "Give me a concise project status summary.",
 *        "operation": "SUMMARY",
 *        "projectId": "PRJ-1001"}'
 * </pre>
 */
@SpringBootApplication
public class EpmpAiApplication {

	/**
	 * Boots the application.
	 *
	 * @param commandLineArguments arguments passed on the command line
	 */
	public static void main(String[] commandLineArguments) {
		SpringApplication.run(EpmpAiApplication.class, commandLineArguments);
	}
}
