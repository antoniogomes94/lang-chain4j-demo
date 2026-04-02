package br.com.isiflix.ai.langchaindemo.web.controller;

import br.com.isiflix.ai.langchaindemo.application.dto.MyMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OllamaControllerTest {

    @Test
    void chatWithOllamaUsesSupplierModel() {
        ChatLanguageModel model = mock(ChatLanguageModel.class);
        when(model.generate("resuma isso")).thenReturn("resumo pronto");

        OllamaController controller = new OllamaController(() -> model);

        String response = controller.chatWithOllama(new MyMessage("resuma isso"));

        assertEquals("resumo pronto", response);
        verify(model).generate("resuma isso");
    }
}

