package br.com.isiflix.ai.langchaindemo.web.controller;

import br.com.isiflix.ai.langchaindemo.application.dto.MyMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.image.ImageModel;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OpenAIControllerTest {

    @Test
    void chatWithOpenAIDefaultConfigUsesInjectedModel() {
        ChatLanguageModel defaultModel = mock(ChatLanguageModel.class);
        ChatLanguageModel endpointModel = mock(ChatLanguageModel.class);
        ImageModel imageModel = mock(ImageModel.class, RETURNS_DEEP_STUBS);
        Environment env = mock(Environment.class);

        when(defaultModel.generate("oi")).thenReturn("resposta-default");

        OpenAIController controller = new OpenAIController(
                defaultModel,
                env,
                ignored -> endpointModel,
                ignored -> imageModel
        );

        String response = controller.chatWithOpenAIDefaultConfig(new MyMessage("oi"));

        assertEquals("resposta-default", response);
        verify(defaultModel).generate("oi");
    }

    @Test
    void chatWithOpenAICreatesModelFromFactoryUsingApiKey() {
        ChatLanguageModel defaultModel = mock(ChatLanguageModel.class);
        ChatLanguageModel endpointModel = mock(ChatLanguageModel.class);
        ImageModel imageModel = mock(ImageModel.class, RETURNS_DEEP_STUBS);
        Environment env = mock(Environment.class);
        AtomicReference<String> capturedApiKey = new AtomicReference<>();

        when(env.getProperty("langchain4j.open-ai.chat-model.api-key")).thenReturn("test-key");
        when(endpointModel.generate("pergunta")).thenReturn("resposta-chat");

        OpenAIController controller = new OpenAIController(
                defaultModel,
                env,
                apiKey -> {
                    capturedApiKey.set(apiKey);
                    return endpointModel;
                },
                ignored -> imageModel
        );

        String response = controller.chatWithOpenAI(new MyMessage("pergunta"));

        assertEquals("resposta-chat", response);
        assertEquals("test-key", capturedApiKey.get());
        verify(endpointModel).generate("pergunta");
    }

    @Test
    void chatWithTemplateDelegatesPromptToModel() {
        ChatLanguageModel defaultModel = mock(ChatLanguageModel.class);
        ChatLanguageModel endpointModel = mock(ChatLanguageModel.class);
        ImageModel imageModel = mock(ImageModel.class, RETURNS_DEEP_STUBS);
        Environment env = mock(Environment.class);

        when(defaultModel.generate(org.mockito.ArgumentMatchers.anyString())).thenReturn("resposta-template");

        OpenAIController controller = new OpenAIController(
                defaultModel,
                env,
                ignored -> endpointModel,
                ignored -> imageModel
        );

        String response = controller.chatWithTemplate(new MyMessage("barulho no motor"));

        assertEquals("resposta-template", response);
        verify(defaultModel).generate(org.mockito.ArgumentMatchers.contains("barulho no motor"));
    }

    @Test
    void generateReceiptBuildsStructuredPrompt() {
        ChatLanguageModel defaultModel = mock(ChatLanguageModel.class);
        ChatLanguageModel endpointModel = mock(ChatLanguageModel.class);
        ImageModel imageModel = mock(ImageModel.class, RETURNS_DEEP_STUBS);
        Environment env = mock(Environment.class);

        when(defaultModel.generate(org.mockito.ArgumentMatchers.anyString())).thenReturn("receita");

        OpenAIController controller = new OpenAIController(
                defaultModel,
                env,
                ignored -> endpointModel,
                ignored -> imageModel
        );

        String response = controller.generateReceipt();

        assertEquals("receita", response);
        verify(defaultModel).generate(org.mockito.ArgumentMatchers.contains("carne"));
    }

    @Test
    void imageWithOpenAIReturnsGeneratedUrl() throws Exception {
        ChatLanguageModel defaultModel = mock(ChatLanguageModel.class);
        ChatLanguageModel endpointModel = mock(ChatLanguageModel.class);
        ImageModel imageModel = mock(ImageModel.class, RETURNS_DEEP_STUBS);
        Environment env = mock(Environment.class);

        when(env.getProperty("langchain4j.open-ai.chat-model.api-key")).thenReturn("img-key");
        when(imageModel.generate("desenho").content().url().toURL().toString())
                .thenReturn("https://img.test/exemplo.png");

        OpenAIController controller = new OpenAIController(
                defaultModel,
                env,
                ignored -> endpointModel,
                apiKey -> {
                    assertEquals("img-key", apiKey);
                    return imageModel;
                }
        );

        String url = controller.imageWithOpenAI(new MyMessage("desenho"));

        assertEquals("https://img.test/exemplo.png", url);
        assertTrue(url.startsWith("https://"));
    }
}

