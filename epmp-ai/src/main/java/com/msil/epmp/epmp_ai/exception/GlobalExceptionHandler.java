package com.msil.epmp.epmp_ai.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Translates unhandled exceptions into an HTTP 500 response.
 *
 * <p>Known defect D-05 (see {@code 01_use_case/GENAI-COVERAGE.md}): the error body is not the RFC 7807
 * problem-details format, the message is specific to text improvement although
 * every endpoint uses this handler, and details go to {@code System.err}
 * instead of the structured logger. Not changed here because they alter behaviour.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String GENERIC_ERROR_MESSAGE = "Text improvement service failed";

    /**
     * Handles any exception not handled elsewhere.
     *
     * <p>The response body deliberately carries a generic message so internal
     * details are not exposed to clients.</p>
     *
     * @param exception the unhandled exception
     * @return HTTP 500 with a generic error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpectedException(Exception exception) {
        System.err.println("Exception Type: " + exception.getClass().getName());
        System.err.println("Exception Message: " + exception.getMessage());
        exception.printStackTrace(System.err);

        return ResponseEntity
                .internalServerError()
                .body(Map.of("error", GENERIC_ERROR_MESSAGE));
    }
}
