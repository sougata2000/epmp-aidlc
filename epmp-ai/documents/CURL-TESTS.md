# epmp-ai curl test commands

Run the curl commands from the `epmp_gen_ai/` project root so uploaded file paths resolve.

For local text and knowledge tests, start PostgreSQL with pgvector and Ollama with `qwen3:4b-instruct` and `nomic-embed-text`. Start the service from `epmp-ai/` with `./mvnw spring-boot:run`.

In the terminal where you run curl, set the base URL.

```bash
BASE_URL=http://localhost:8080
```

## 1. Text operations: `POST /api/v1/ai/text/process`

Valid `operation` values: `SPELL_CHECK`, `IMPROVE`, `SHORTEN`, `EXECUTIVE`, `SUMMARY`.

### 1.1 SPELL_CHECK
```bash
curl -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{
    "text": "Porject Alpha has complted planing and resorce conflicts wer identifed for July.",
    "operation": "SPELL_CHECK"
  }'
```

### 1.2 IMPROVE
```bash
curl -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{
    "text": "The project have been delayed because resource are not available.",
    "operation": "IMPROVE"
  }'
```

### 1.3 SHORTEN
```bash
curl -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{
    "text": "Project Alpha has completed the planning phase and, as part of that work, the team identified a number of resource conflicts that are expected to affect the schedule in July.",
    "operation": "SHORTEN"
  }'
```

### 1.4 EXECUTIVE
```bash
curl -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{
    "text": "We finished planning for Project Alpha but we found that some people are needed on two things at once in July.",
    "operation": "EXECUTIVE"
  }'
```

### 1.5 SUMMARY without a project ID
```bash
curl -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{
    "text": "Project Alpha has completed planning. Resource conflicts were identified for July.",
    "operation": "SUMMARY"
  }'
```

### 1.6 SUMMARY with a project ID (adds verified project data and the rule result)
```bash
curl -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{
    "text": "Give me a concise project status summary.",
    "operation": "SUMMARY",
    "projectId": "PRJ-1001"
  }'
```

### 1.7 Negative: blank text (expect a validation failure)
```bash
curl -i -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{"text": "", "operation": "IMPROVE"}'
```

### 1.8 Negative: missing operation
```bash
curl -i -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{"text": "Some text"}'
```

### 1.9 Negative: unknown operation
```bash
curl -i -X POST "$BASE_URL/api/v1/ai/text/process" \
  -H "Content-Type: application/json" \
  -d '{"text": "Some text", "operation": "TRANSLATE"}'
```

Note: `GlobalExceptionHandler` currently turns validation errors into HTTP 500 (defect D-05). The correct result is HTTP 400.

## 2. Dummy business API: `GET /api/v1/dummy/projects/{projectId}`

```bash
curl "$BASE_URL/api/v1/dummy/projects/PRJ-1001"
```

Expected: a JSON project with status `DELAYED`, 3 open risks and 65 percent completion.

## 3. Knowledge base

### 3.1 Upload a document: `POST /api/v1/knowledge/documents`

Index the risk PDF in the knowledge base for `PRJ-1001`.

```bash
curl -X POST "$BASE_URL/api/v1/knowledge/documents" \
  -F "file=@./epmp-ai/documents/EPMP_Risk.pdf" \
  -F "projectId=PRJ-1001"
```

With the current chunking settings, expect HTTP 200 and two indexed chunks.

```json
{"projectId":"PRJ-1001","filename":"EPMP_Risk.pdf","chunksCreated":2,"status":"INDEXED"}
```

If curl reports error 26, check that `./epmp-ai/documents/EPMP_Risk.pdf` is readable from your current directory.

For the Project Alpha text fixture, use the same endpoint with the text file.

```bash
curl -X POST "$BASE_URL/api/v1/knowledge/documents" \
  -F "file=@./epmp-ai/documents/project-alpha.txt" \
  -F "projectId=PRJ-1001"
```

#### Embedding dimensions

An embedding represents a text chunk as a list of numbers for similarity search. The dimension is the number of entries in that list. The current Ollama model, `nomic-embed-text`, returns 768 entries, so PostgreSQL stores each embedding in a `vector(768)` column. A `vector(1536)` column requires 1,536 entries. Retrieval quality depends on the model and how it performs on your documents and queries.

During PDF ingestion, a legacy `vector(1536)` column rejects the 768-entry embeddings with `expected 1536 dimensions, not 768`. The API may show the generic HTTP 500 response, while the server console shows the database error. The migration corrects an empty legacy table on Spring Boot startup and stops with an error if the 1536-dimensional table contains embeddings. [Flyway V3](../src/main/resources/db/migration/V3__align_vector_store_embedding_dimension.sql)

To check the column type, run this in the database used by the application.

```sql
SELECT format_type(atttypid, atttypmod) AS embedding_type
FROM pg_attribute
WHERE attrelid = 'public.vector_store'::regclass
  AND attname = 'embedding'
  AND NOT attisdropped;
```

When switching to Vertex AI with `gemini-embedding-001`, set `spring.ai.google.genai.embedding.text.dimensions` to 768 to match the current schema. Re-index the source documents in a clean Vertex index even when the two models return the same number of entries. If you choose 1536, use a matching `vector(1536)` store and generate both document and query embeddings with the same configured model and dimension. [Vertex AI embedding dimensions](https://docs.cloud.google.com/gemini-enterprise-agent-platform/models/embeddings/get-text-embeddings)

### 3.2 Ask a question: `POST /api/v1/knowledge/ask`
```bash
curl -X POST "$BASE_URL/api/v1/knowledge/ask" \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is the primary risk of the project?",
    "projectId": "PRJ-1001"
  }'
```

```bash
curl -X POST "$BASE_URL/api/v1/knowledge/ask" \
  -H "Content-Type: application/json" \
  -d '{
    "question": "When is System Integration Testing planned?",
    "projectId": "PRJ-1001"
  }'
```

### 3.3 Ask about something not in the document (expect "information not available")
```bash
curl -X POST "$BASE_URL/api/v1/knowledge/ask" \
  -H "Content-Type: application/json" \
  -d '{
    "question": "Who is the project sponsor?",
    "projectId": "PRJ-1001"
  }'
```

### 3.4 Ask against a project with no uploaded documents
```bash
curl -X POST "$BASE_URL/api/v1/knowledge/ask" \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is the primary risk of the project?",
    "projectId": "PRJ-9999"
  }'
```

### 3.5 Negative: blank question or project ID
```bash
curl -i -X POST "$BASE_URL/api/v1/knowledge/ask" \
  -H "Content-Type: application/json" \
  -d '{"question": "", "projectId": ""}'
```

### 3.6 Negative: upload without a file
```bash
curl -i -X POST "$BASE_URL/api/v1/knowledge/documents" \
  -F "projectId=PRJ-1001"
```

### 3.7 Security probe: filter injection (defect D-01)
Run only against a local test database. A crafted project ID changes the vector-store filter, because it is built by string concatenation.
```bash
curl -i -X POST "$BASE_URL/api/v1/knowledge/ask" \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is the primary risk of the project?",
    "projectId": "x'"'"' || projectId != '"'"'x"
  }'
```
After D-01 is fixed, this must be rejected or return no chunks from other projects.

## 4. Health
```bash
curl "$BASE_URL/actuator/health"
```

## 5. Google Cloud Storage upload and credentials

`POST /api/files` uploads the file bytes to the configured Google Cloud Storage bucket. Use the knowledge endpoint in section 3 to index the PDF for search.

### 5.1 Local Spring Boot run

From the host terminal, sign in using an account that can create objects in the target bucket.

```bash
gcloud auth application-default login
```

On macOS, this writes Application Default Credentials (ADC) to `~/.config/gcloud/application_default_credentials.json`. Restart Spring Boot after signing in. [Google Cloud ADC lookup](https://docs.cloud.google.com/docs/authentication/application-default-credentials)

[application.yml](../src/main/resources/application.yml) reads `GCS_PROJECT_ID` and `GCS_BUCKET` from the app's environment. Their defaults are `epmp-test` and `epmp-document`. To use a different destination, set both variables in the shell or IntelliJ run configuration that starts Spring Boot. Permissions are granted separately. The runtime identity needs `roles/storage.objectCreator` on the upload bucket. [Cloud Storage IAM roles](https://docs.cloud.google.com/storage/docs/access-control/iam-roles)

From the project root, test the GCS upload.

```bash
curl -i -F 'file=@./epmp-ai/documents/EPMP_Risk.pdf;type=application/pdf' \
  "$BASE_URL/api/files"
```

Expect HTTP 201 with a `gcsUri`. If the API returns a generic HTTP 500, check `Exception Type` and `Exception Message` in the Spring Boot console.

### 5.2 Local Podman run

With the `epmp-text-ai` image built locally, mount your local ADC as a secret. The app runs as UID and GID `10001`. Run these commands from the project root. [Podman secret mount options](https://docs.podman.io/en/latest/markdown/podman-run.1.html#secret-secret-opt-opt)

```bash
podman secret create epmp-local-adc \
  "$HOME/.config/gcloud/application_default_credentials.json"

podman run --rm -p 127.0.0.1:8081:8080 \
  --env-file ./epmp-ai/.env.container \
  --secret epmp-local-adc,type=mount,uid=10001,gid=10001,mode=0400 \
  -e GOOGLE_APPLICATION_CREDENTIALS=/run/secrets/epmp-local-adc \
  epmp-text-ai
```

In a separate terminal, set `BASE_URL=http://localhost:8081` and run the curl tests from the project root. The environment file supplies settings such as `GCS_BUCKET`. The mounted secret supplies the credentials.

### 5.3 Deployed containers

Use a dedicated runtime identity. On Cloud Run, attach a Google service account to the service. On GKE, assign a Kubernetes service account and configure Workload Identity Federation for GKE. For containers hosted outside Google Cloud, use Workload Identity Federation with the host's identity and set `GOOGLE_APPLICATION_CREDENTIALS` to the mounted federation configuration. Keep local credential JSON outside the container image and source control. [Cloud Run service identity](https://docs.cloud.google.com/run/docs/securing/service-identity) · [GKE workload identity](https://docs.cloud.google.com/kubernetes-engine/docs/how-to/workload-identity) · [Federation for external workloads](https://docs.cloud.google.com/iam/docs/workload-identity-federation-with-other-providers)

When Vertex AI is enabled, grant the runtime identity `roles/aiplatform.user` in the Vertex AI project in addition to its bucket-level upload permission. [Vertex AI access](https://docs.cloud.google.com/workflows/docs/tutorials/use-vertex-ai-models)

## Notes
- Each test needs the model route available. A model failure returns HTTP 500 with `{"error":"Text improvement service failed"}`.
- Valid JSON needs every string closed with `"` and every pair separated by a comma. The example `...for July "operation": ...` in the request would fail to parse.
