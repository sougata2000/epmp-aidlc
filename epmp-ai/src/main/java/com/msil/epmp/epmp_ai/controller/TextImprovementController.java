package com.msil.epmp.epmp_ai.controller;

import com.msil.epmp.epmp_ai.model.TextImprovementRequest;
import com.msil.epmp.epmp_ai.model.TextImprovementResponse;
import com.msil.epmp.epmp_ai.service.TextImprovementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for AI text operations (spell check, improve, shorten, executive rewrite, summary).
 */
@RestController
@RequestMapping("/api/v1/ai/text")
public class TextImprovementController {

    private final TextImprovementService textImprovementService;

    /**
     * @param textImprovementService service that performs the text operation
     */
    public TextImprovementController(TextImprovementService textImprovementService) {
        this.textImprovementService = textImprovementService;
    }

    /**
     * Runs the requested text operation.
     *
     * <p>{@code POST /api/v1/ai/text/process}. Known defect D-05: validation failures are
     * currently caught by {@code GlobalExceptionHandler} and returned as HTTP 500, not 400.</p>
     *
     * @param request the text, the operation, and an optional project ID for the SUMMARY operation
     * @return the original and the AI-produced text
     */
    @PostMapping("/process")
    public ResponseEntity<TextImprovementResponse> processText(
            @Valid @RequestBody TextImprovementRequest request) {
        return ResponseEntity.ok(textImprovementService.improveText(request));
    }
}
