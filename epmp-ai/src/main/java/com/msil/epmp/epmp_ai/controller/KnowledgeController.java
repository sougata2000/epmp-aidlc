package com.msil.epmp.epmp_ai.controller;

import com.msil.epmp.epmp_ai.model.RagRequest;
import com.msil.epmp.epmp_ai.model.RagResponse;
import com.msil.epmp.epmp_ai.rag.DocumentIngestionService;
import com.msil.epmp.epmp_ai.rag.RagService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * REST endpoints for the project knowledge base: document upload and question answering (RAG).
 */
@RestController
@RequestMapping("/api/v1/knowledge")
public class KnowledgeController {

    private static final String INDEXED_STATUS = "INDEXED";

    private final DocumentIngestionService documentIngestionService;
    private final RagService ragService;

    /**
     * @param documentIngestionService service that chunks, embeds and stores documents
     * @param ragService               service that answers questions from stored chunks
     */
    public KnowledgeController(
            DocumentIngestionService documentIngestionService,
            RagService ragService) {
        this.documentIngestionService = documentIngestionService;
        this.ragService = ragService;
    }

    /**
     * Uploads a document and indexes it under a project.
     *
     * <p>{@code POST /api/v1/knowledge/documents} (multipart form data).</p>
     *
     * @param uploadedFile the document to index; any format the Tika reader supports
     * @param projectId    the project the document belongs to; later used to scope retrieval
     * @return the project ID, file name, number of chunks created and the status {@code INDEXED}
     * @throws IOException if the uploaded bytes cannot be read
     */
    @PostMapping(
            value = "/documents",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<Map<String, Object>> uploadDocument(
            @RequestParam("file") MultipartFile uploadedFile,
            @RequestParam("projectId") String projectId)
            throws IOException {
        int chunksCreated = documentIngestionService.ingestDocument(uploadedFile, projectId);

        return ResponseEntity.ok(
                Map.of(
                        "projectId", projectId,
                        "filename", uploadedFile.getOriginalFilename(),
                        "chunksCreated", chunksCreated,
                        "status", INDEXED_STATUS
                )
        );
    }

    /**
     * Answers a question from the project's indexed documents and verified project data.
     *
     * <p>{@code POST /api/v1/knowledge/ask}.</p>
     *
     * @param request the question and the project to search within
     * @return the answer plus the chunks that were supplied to the model
     */
    @PostMapping("/ask")
    public ResponseEntity<RagResponse> askQuestion(
            @Valid @RequestBody RagRequest request) {
        return ResponseEntity.ok(ragService.answerQuestion(request));
    }
}
