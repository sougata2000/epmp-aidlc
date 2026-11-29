package com.msil.epmp.epmp_ai.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Turns an uploaded document into searchable chunks in the vector store.
 *
 * <p>Pipeline: extract text, attach source metadata, split into chunks, number the chunks,
 * then embed and store them.</p>
 */
@Service
public class DocumentIngestionService {

    /** Metadata keys written on every chunk. {@link RagService} filters retrieval on the project key. */
    public static final String METADATA_DOCUMENT_ID = "documentId";
    public static final String METADATA_PROJECT_ID = "projectId";
    public static final String METADATA_FILENAME = "filename";
    public static final String METADATA_INGESTED_AT = "ingestedAt";
    public static final String METADATA_CHUNK_NUMBER = "chunkNumber";

    /** Name given to the in-memory resource when the upload has no file name. */
    private static final String FALLBACK_RESOURCE_NAME = "document";

    /** Value stored in chunk metadata when the upload has no file name. */
    private static final String FALLBACK_METADATA_FILENAME = "unknown";

    /** Target chunk size in tokens. */
    private static final int CHUNK_SIZE_TOKENS = 500;

    /** Smallest chunk size in characters before the splitter looks for a break point. */
    private static final int MIN_CHUNK_SIZE_CHARS = 200;

    /** Chunks shorter than this many characters are not embedded. */
    private static final int MIN_CHUNK_LENGTH_TO_EMBED = 20;

    /** Upper bound on chunks per document, to limit cost for very large files. */
    private static final int MAX_CHUNKS_PER_DOCUMENT = 5000;

    private final VectorStore vectorStore;

    /**
     * @param vectorStore pgvector-backed store that embeds and persists chunks
     */
    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * Extracts, chunks, embeds and stores one document under a project.
     *
     * @param uploadedFile the document to index
     * @param projectId    the project the chunks belong to
     * @return the number of chunks stored
     * @throws IOException if the uploaded bytes cannot be read
     */
    public int ingestDocument(MultipartFile uploadedFile, String projectId) throws IOException {
        String documentId = UUID.randomUUID().toString();
        String originalFilename = uploadedFile.getOriginalFilename();

        // The Tika reader needs a file name to detect the format, so wrap the bytes in a
        // resource that reports one.
        Resource documentResource = new ByteArrayResource(uploadedFile.getBytes()) {
            @Override
            public String getFilename() {
                return Objects.requireNonNullElse(originalFilename, FALLBACK_RESOURCE_NAME);
            }
        };

        // 1. Extract text
        List<Document> extractedDocuments = new TikaDocumentReader(documentResource).read();

        // 2. Add source metadata
        List<Document> documentsWithMetadata = extractedDocuments.stream()
                .map(extractedDocument -> extractedDocument.mutate()
                        .metadata(METADATA_DOCUMENT_ID, documentId)
                        .metadata(METADATA_PROJECT_ID, projectId)
                        .metadata(METADATA_FILENAME,
                                Objects.requireNonNullElse(originalFilename, FALLBACK_METADATA_FILENAME))
                        .metadata(METADATA_INGESTED_AT, Instant.now().toString())
                        .build())
                .toList();

        // 3. Split into chunks
        TokenTextSplitter textSplitter = TokenTextSplitter.builder()
                .withChunkSize(CHUNK_SIZE_TOKENS)
                .withMinChunkSizeChars(MIN_CHUNK_SIZE_CHARS)
                .withMinChunkLengthToEmbed(MIN_CHUNK_LENGTH_TO_EMBED)
                .withMaxNumChunks(MAX_CHUNKS_PER_DOCUMENT)
                .withKeepSeparator(true)
                .build();
        List<Document> chunks = textSplitter.apply(documentsWithMetadata);

        // 4. Number the chunks from 1 so a chunk can be located in the source document
        AtomicInteger nextChunkNumber = new AtomicInteger(1);
        List<Document> numberedChunks = chunks.stream()
                .map(chunk -> chunk.mutate()
                        .metadata(METADATA_CHUNK_NUMBER, nextChunkNumber.getAndIncrement())
                        .build())
                .toList();

        // 5. Embed and store in pgvector
        vectorStore.add(numberedChunks);

        return numberedChunks.size();
    }
}
