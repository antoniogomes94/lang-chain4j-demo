package br.com.isiflix.ai.langchaindemo.application.prompt;

public final class SentimentPrompt {

    private SentimentPrompt() {}

    public static final String TEMPLATE =
            "Você é um especialista em análise de sentimentos linguísticos com experiência no setor de seguros.\n\n" +
            "Analise o seguinte texto de descrição de abertura de sinistro e identifique os sentimentos presentes na escrita do segurado.\n\n" +
            "DESCRIÇÃO DO SINISTRO:\n" +
            "\"{{descricao}}\"\n\n" +
            "Retorne EXCLUSIVAMENTE um JSON válido com a estrutura abaixo, sem nenhum texto adicional, markdown ou explicação fora do JSON:\n\n" +
            "{\n" +
            "  \"sentimentos\": {\n" +
            "    \"medo\":      <número de 0.0 a 1.0>,\n" +
            "    \"raiva\":     <número de 0.0 a 1.0>,\n" +
            "    \"tristeza\":  <número de 0.0 a 1.0>,\n" +
            "    \"desespero\": <número de 0.0 a 1.0>,\n" +
            "    \"surpresa\":  <número de 0.0 a 1.0>,\n" +
            "    \"alivio\":    <número de 0.0 a 1.0>,\n" +
            "    \"confusao\":  <número de 0.0 a 1.0>,\n" +
            "    \"calma\":     <número de 0.0 a 1.0>\n" +
            "  },\n" +
            "  \"sentimento_dominante\": \"<nome do sentimento com maior score>\",\n" +
            "  \"valencia\": \"<positivo|negativo|neutro|misto>\",\n" +
            "  \"intensidade_geral\": <número de 0.0 a 1.0>,\n" +
            "  \"confiabilidade_analise\": <número de 0.0 a 1.0>,\n" +
            "  \"justificativa\": \"<breve explicação dos sinais linguísticos que fundamentam a análise>\"\n" +
            "}\n\n" +
            "Critérios obrigatórios:\n" +
            "- Os scores de sentimentos são INDEPENDENTES entre si (não precisam somar 1.0)\n" +
            "- Score 0.0 = sentimento ausente; Score 1.0 = sentimento fortíssimo e explícito\n" +
            "- A \"intensidade_geral\" representa a carga emocional total do texto (0 = completamente neutro, 1 = extremamente carregado)\n" +
            "- A \"confiabilidade_analise\" deve ser MENOR quando:\n" +
            "    * O texto tem menos de 20 palavras\n" +
            "    * A linguagem é puramente técnica ou burocrática sem marcadores emocionais\n" +
            "    * O texto está fragmentado, com erros graves ou sem sentido\n" +
            "    * Há ambiguidade alta sobre o estado emocional do autor\n" +
            "- A \"justificativa\" deve citar palavras ou trechos específicos do texto original";
}
