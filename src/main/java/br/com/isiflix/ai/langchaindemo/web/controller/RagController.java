package br.com.isiflix.ai.langchaindemo.web.controller;

import br.com.isiflix.ai.langchaindemo.application.assistant.Assistant;
import br.com.isiflix.ai.langchaindemo.application.dto.MyMessage;
import br.com.isiflix.ai.langchaindemo.infrastructure.rag.RAGConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {
    private static final Logger log = LoggerFactory.getLogger(RagController.class);

    private final RAGConfiguration ragConfig;
    private Assistant assistant;

    public RagController(RAGConfiguration ragConfig) {
        this.ragConfig = ragConfig;
    }

    @PostMapping("/ragchat")
    public String chatWithRag(@RequestBody MyMessage myMessage) {
        try {
            if (assistant == null) {
                assistant = ragConfig.configure();
            }
            return assistant.answer(myMessage.message());
        }
        catch (Exception ex) {
            log.error("Falha ao processar /ragchat", ex);
        }
        return null;
    }
}