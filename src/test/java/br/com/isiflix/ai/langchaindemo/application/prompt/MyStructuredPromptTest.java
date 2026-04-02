package br.com.isiflix.ai.langchaindemo.application.prompt;

import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.structured.StructuredPromptProcessor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MyStructuredPromptTest {

    @Test
    void structuredPromptContainsProvidedFields() {
        MyStructuredPrompt.ReceiptPrompt receiptPrompt = new MyStructuredPrompt.ReceiptPrompt();
        receiptPrompt.prato = "massa";
        receiptPrompt.ingredientes = List.of("tomate", "alho");

        Prompt prompt = StructuredPromptProcessor.toPrompt(receiptPrompt);

        assertTrue(prompt.text().contains("massa"));
        assertTrue(prompt.text().contains("tomate"));
    }
}

