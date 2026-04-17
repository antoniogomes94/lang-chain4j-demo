# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Run the application (requires OPENAI_KEY env var)
export OPENAI_KEY="your_key"
./mvnw spring-boot:run

# Run all tests
./mvnw clean test

# Run a single test class
./mvnw test -Dtest=OpenAIControllerTest

# Build without tests
./mvnw clean package -DskipTests
```

The app starts on `http://localhost:8000`.

## Architecture

Spring Boot 4 + LangChain4j 0.29.1 application on Java 25 demonstrating multiple AI integration patterns.

**Layer structure:**
- `web/controller` — REST controllers, one per AI feature set
- `application/` — DTOs (`MyMessage` record), prompt definitions (`MyStructuredPrompt`), and the `Assistant` interface
- `infrastructure/rag/` — `RAGConfiguration` builds and wires the RAG pipeline (document loading → embedding → retrieval)

**Key design decisions:**

`OpenAIController` uses factory functions (`Function<String, ChatLanguageModel>`) injected via a package-private constructor, which allows tests to substitute mock models without Spring context. The production `@Autowired` constructor wires in the real OpenAI factories.

`RagController` lazily initializes the `Assistant` on first request via `RAGConfiguration.configure()`. The `Assistant` interface is implemented at runtime by LangChain4j's `AiServices` proxy, which attaches the chat memory and `ContentRetriever` automatically.

`RAGConfiguration` loads all `*.txt` files from `classpath*:rag/**/*.txt` at configure-time, embeds them into an `InMemoryEmbeddingStore` using the bundled `all-MiniLM-L6-v2` model (no external call needed for embeddings), and creates an `EmbeddingStoreContentRetriever`. If no documents are found, the assistant still works but without RAG context.

**RAG documents:** Place `.txt` files under `src/main/resources/rag/` (subdirectories are supported). They are picked up automatically on the next application start.

## Configuration

| Property | Default | Notes |
|---|---|---|
| `server.port` | `8000` | — |
| `langchain4j.open-ai.chat-model.api-key` | `${OPENAI_KEY:}` | Required for OpenAI and RAG endpoints |
| `app.rag.path` | `rag` | Classpath-relative path scanned for `.txt` files |

Ollama endpoints connect to `http://localhost:11434` (hardcoded in `OllamaController`); no API key needed.
