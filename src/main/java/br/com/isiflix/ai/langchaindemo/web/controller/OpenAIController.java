package br.com.isiflix.ai.langchaindemo.web.controller;

import br.com.isiflix.ai.langchaindemo.application.dto.MyMessage;
import br.com.isiflix.ai.langchaindemo.application.prompt.MyStructuredPrompt;
import br.com.isiflix.ai.langchaindemo.application.prompt.SentimentPrompt;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.image.ImageModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.input.structured.StructuredPromptProcessor;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiImageModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@RestController
public class OpenAIController {
    private final ChatLanguageModel model;
    private final Environment env;
    private final Function<String, ChatLanguageModel> openAiChatModelFactory;
    private final Function<String, ImageModel> openAiImageModelFactory;

    @Autowired
    public OpenAIController(ChatLanguageModel model, Environment env) {
        this(
                model,
                env,
                apiKey -> new OpenAiChatModel.OpenAiChatModelBuilder()
                        .apiKey(apiKey)
                        .temperature(0.5)
                        .modelName("gpt-4o-mini")
                        .build(),
                apiKey -> new OpenAiImageModel.OpenAiImageModelBuilder()
                        .apiKey(apiKey)
                        .modelName("dall-e")
                        .build()
        );
    }

    OpenAIController(
            ChatLanguageModel model,
            Environment env,
            Function<String, ChatLanguageModel> openAiChatModelFactory,
            Function<String, ImageModel> openAiImageModelFactory
    ) {
        this.model = model;
        this.env = env;
        this.openAiChatModelFactory = openAiChatModelFactory;
        this.openAiImageModelFactory = openAiImageModelFactory;
    }

    @PostMapping("/chat/default-config")
    public String chatWithOpenAIDefaultConfig
            (@RequestBody MyMessage myMessage) {
        return model.generate(myMessage.message());
    }

    @PostMapping("/chat")
    public String chatWithOpenAI
            (@RequestBody MyMessage myMessage) {
        ChatLanguageModel openAiModel = openAiChatModelFactory.apply(
                env.getProperty("langchain4j.open-ai.chat-model.api-key")
        );
        return openAiModel.generate(myMessage.message());
    }

    @PostMapping("/template")
    public String chatWithTemplate(@RequestBody MyMessage myMessage) {
        PromptTemplate template =
                PromptTemplate.from("Você é um mecânico de veículos profissonal. " +
                        "Você deve fornecer respostas para a seguinte pergunta: {{question}}. " +
                        "Não use termos técnicos. Use uma linguagem de fácil compreensão para leigos");
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("question", myMessage.message());
        Prompt prompt = template.apply(mapa);
        return model.generate(prompt.text());
    }

    @GetMapping("/receita")
    public String generateReceipt() {
        MyStructuredPrompt.ReceiptPrompt rcPrompt = new MyStructuredPrompt.ReceiptPrompt();
        rcPrompt.ingredientes = Arrays.asList("carne", "tomate",
                "cebola", "pimentão");
        rcPrompt.prato = "assado";
        Prompt prompt = StructuredPromptProcessor.toPrompt(rcPrompt);
        return model.generate(prompt.text());
    }

    @PostMapping("/chat/sentimentos")
    public String analisarSentimentosOpenAI(@RequestBody MyMessage myMessage) {
        PromptTemplate template = PromptTemplate.from(SentimentPrompt.TEMPLATE);
        Map<String, Object> vars = new HashMap<>();
        vars.put("descricao", myMessage.message());
        return model.generate(template.apply(vars).text());
    }

    @PostMapping("/image")
    public String imageWithOpenAI
            (@RequestBody MyMessage myMessage)
            throws Exception {
        ImageModel imageModel = openAiImageModelFactory.apply(
                env.getProperty("langchain4j.open-ai.chat-model.api-key")
        );
        return imageModel.generate(myMessage.message())
                .content().url().toURL().toString();
    }

}