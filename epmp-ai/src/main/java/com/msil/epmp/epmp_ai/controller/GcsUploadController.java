package com.msil.epmp.epmp_ai.controller;

import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class GcsUploadController {

    private final Storage storage;
    private final String bucket;

    public GcsUploadController(
            @Value("${app.gcs.project-id}") String projectId,
            @Value("${app.gcs.bucket}") String bucket) {
        this.storage = StorageOptions.newBuilder()
                .setProjectId(projectId)
                .build()
                .getService();
        this.bucket = bucket;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> upload(@RequestParam("file") MultipartFile file)
            throws IOException {

        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }

        String objectName = "demo/" + UUID.randomUUID();
        BlobInfo object = BlobInfo.newBuilder(bucket, objectName)
                .setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE)
                .build();

        try (InputStream input = file.getInputStream()) {
            storage.createFrom(object, input, Storage.BlobWriteOption.doesNotExist());
        }

        return Map.of("gcsUri", "gs://" + bucket + "/" + objectName);
    }
}