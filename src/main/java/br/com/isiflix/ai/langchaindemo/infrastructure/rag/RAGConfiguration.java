package br.com.isiflix.ai.langchaindemo.infrastructure.rag;

import br.com.isiflix.ai.langchaindemo.application.assistant.Assistant;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class RAGConfiguration {
    private static final Logger log = LoggerFactory.getLogger(RAGConfiguration.class);

    private final Environment env;
    private final String ragPath;

    public RAGConfiguration(Environment env, @Value("${app.rag.path:rag}") String ragPath) {
        this.env = env;
        this.ragPath = ragPath;
    }


    public Assistant configure() {
        List<Document> docs = loadRagDocuments();

        // usamos o AIServices para criar a instancia do Assistant
        AiServices<Assistant> assistantBuilder = AiServices.builder(Assistant.class)
                .chatLanguageModel(
                        OpenAiChatModel.withApiKey(env.getProperty("langchain4j.open-ai.chat-model.api-key")))
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10));

        if (docs.isEmpty()) {
            log.warn("Nenhum arquivo .txt foi encontrado em classpath:{}/**/*.txt. Seguindo sem RAG.", ragPath);
        } else {
            assistantBuilder.contentRetriever(createContentRetriever(docs));
            log.info("RAG carregado com {} documento(s) em classpath:{}/**/*.txt.", docs.size(), ragPath);
        }

        return assistantBuilder.build();
    }

    private List<Document> loadRagDocuments() {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        String pattern = "classpath*:" + ragPath + "/**/*.txt";
        List<Document> documents = new ArrayList<>();

        try {
            Resource[] resources = resolver.getResources(pattern);
            for (Resource resource : resources) {
                if (!resource.exists() || !resource.isReadable()) {
                    continue;
                }
                try {
                    String text = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    if (text.isBlank()) {
                        continue;
                    }
                    Metadata metadata = Metadata.from(Document.FILE_NAME, resource.getFilename())
                            .add(Document.URL, resource.getDescription());
                    documents.add(Document.from(text, metadata));
                } catch (IOException ex) {
                    log.warn("Falha ao ler recurso RAG {}. Arquivo ignorado.", resource.getDescription(), ex);
                }
            }
        } catch (IOException ex) {
            log.warn("Falha ao carregar documentos RAG usando o padrão {}. Seguindo sem RAG.", pattern, ex);
        }

        return documents;
    }

    public static ContentRetriever createContentRetriever(List<Document> documents) {
        // Paso 1 Aqui criamos uma estrutura em memoria
        // para armazenar os Embeddings
        InMemoryEmbeddingStore<TextSegment> embeddingStore =
                new InMemoryEmbeddingStore<>();
        // Aqui fazemos a "ingestao" dos documentos.
        // Neste metodo ingest que ocorre a conversao dos tokens
        //em distancias semanticas
        EmbeddingStoreIngestor.ingest(documents, embeddingStore);
        // aqui criamos nosso mecanismo de recuperacao a
        // partir do componente de armazenamento.
        return EmbeddingStoreContentRetriever.from(embeddingStore);
    }
}