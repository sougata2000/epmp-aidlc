# Technology

- Java 21, Spring Boot 4.1.1, Spring AI 2.0.1, Maven (`epmp-ai/mvnw`).
- Models: Ollama (`qwen3:4b-instruct`, `nomic-embed-text`) in the POC. The approved model route is open (Q-AI-02).
- Store: PostgreSQL with pgvector (table `vector_store`, HNSW, cosine). Schema is owned by Flyway migrations in
  `epmp-ai/src/main/resources/db/migration`. Spring AI start-up schema creation is off.
- Config: `epmp-ai/src/main/resources/Application.yml` (and `config.yml` for prompts). `DB_PASSWORD` comes from the environment.
- Security: follow `.kiro/skills/springboot-secure-code-writer` and `00_global/SECURITY-STANDARDS.md`.
- Check command: `cd epmp-ai && ./mvnw clean test`.
