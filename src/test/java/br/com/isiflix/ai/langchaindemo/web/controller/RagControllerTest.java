package br.com.isiflix.ai.langchaindemo.web.controller;

import br.com.isiflix.ai.langchaindemo.application.assistant.Assistant;
import br.com.isiflix.ai.langchaindemo.application.dto.MyMessage;
import br.com.isiflix.ai.langchaindemo.infrastructure.rag.RAGConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RagControllerTest {

    @Test
    void chatWithRagInitializesAssistantOnceAndReusesIt() {
        RAGConfiguration ragConfiguration = mock(RAGConfiguration.class);
        Assistant assistant = mock(Assistant.class);

        when(ragConfiguration.configure()).thenReturn(assistant);
        when(assistant.answer("primeira")).thenReturn("resposta-1");
        when(assistant.answer("segunda")).thenReturn("resposta-2");

        RagController controller = new RagController(ragConfiguration);

        String first = controller.chatWithRag(new MyMessage("primeira"));
        String second = controller.chatWithRag(new MyMessage("segunda"));

        assertEquals("resposta-1", first);
        assertEquals("resposta-2", second);
        verify(ragConfiguration, times(1)).configure();
        verify(assistant).answer("primeira");
        verify(assistant).answer("segunda");
    }

    @Test
    void chatWithRagReturnsNullWhenInitializationFails() {
        RAGConfiguration ragConfiguration = mock(RAGConfiguration.class);
        when(ragConfiguration.configure()).thenThrow(new RuntimeException("erro"));

        RagController controller = new RagController(ragConfiguration);

        String response = controller.chatWithRag(new MyMessage("teste"));

        assertNull(response);
        verify(ragConfiguration).configure();
    }
}

