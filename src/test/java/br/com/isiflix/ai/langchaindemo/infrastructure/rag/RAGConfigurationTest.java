package br.com.isiflix.ai.langchaindemo.infrastructure.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class RAGConfigurationTest {

    @Test
    void loadRagDocumentsFindsTxtFilesInResources() throws Exception {
        Environment environment = mock(Environment.class);
        RAGConfiguration configuration = new RAGConfiguration(environment, "rag");

        Method loadMethod = RAGConfiguration.class.getDeclaredMethod("loadRagDocuments");
        loadMethod.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Document> documents = (List<Document>) loadMethod.invoke(configuration);

        assertFalse(documents.isEmpty());
        assertNotNull(documents.getFirst().text());
    }

    @Test
    void createContentRetrieverBuildsRetrieverForDocuments() {
        List<Document> documents = List.of(
                Document.from("Antonio trabalhou em projetos de IA e software")
        );

        ContentRetriever retriever = RAGConfiguration.createContentRetriever(documents);

        assertNotNull(retriever);
    }
}


