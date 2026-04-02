package br.com.isiflix.ai.langchaindemo.application.prompt;

import dev.langchain4j.model.input.structured.StructuredPrompt;

import java.util.List;

public class MyStructuredPrompt {
    @StructuredPrompt({
            "Crie uma receita de {{prato}} que possa ser preparada" +
                    " usando somente {{ingredientes}}.",
            "Estruture a sua resposta da seguinte maneira:",
            "Nome da REceita: ...",
            "Descrição: ...",
            "Tempo de Preparo: ...",
            "Ingredientes necessarios:",
            "- ...",
            "- ...",
            "Instruções:",
            "- ...",
            "- ..."
    })

    public static class ReceiptPrompt {
        public String prato;
        public List<String> ingredientes;
    }
}