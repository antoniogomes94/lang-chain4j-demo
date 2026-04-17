package br.com.isiflix.ai.langchaindemo.web.controller;

import br.com.isiflix.ai.langchaindemo.application.dto.MyMessage;
import br.com.isiflix.ai.langchaindemo.application.prompt.SentimentPrompt;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.ollama.OllamaChatModel;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@RestController
public class OllamaController {
    private final Supplier<ChatLanguageModel> ollamaModelSupplier;

    public OllamaController() {
        this(() -> new OllamaChatModel.OllamaChatModelBuilder()
                .baseUrl("http://localhost:11434")
                .modelName("llama3.2")
                .timeout(Duration.ofSeconds(300))
                .build());
    }

    OllamaController(Supplier<ChatLanguageModel> ollamaModelSupplier) {
        this.ollamaModelSupplier = ollamaModelSupplier;
    }

    @PostMapping("/chatollama")
    public String chatWithOllama(
            @RequestBody MyMessage message) {
        ChatLanguageModel ollamaChat = ollamaModelSupplier.get();
        return ollamaChat.generate(message.message());
    }

    @PostMapping("/chatollama/sentimentos")
    public String analisarSentimentosOllama(@RequestBody MyMessage message) {
        ChatLanguageModel ollamaChat = ollamaModelSupplier.get();
        PromptTemplate template = PromptTemplate.from(SentimentPrompt.TEMPLATE);
        Map<String, Object> vars = new HashMap<>();
        vars.put("descricao", message.message());
        return ollamaChat.generate(template.apply(vars).text());
    }
}