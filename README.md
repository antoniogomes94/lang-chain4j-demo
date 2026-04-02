# LangChain Demo (Spring Boot)

Projeto de estudo com Spring Boot e LangChain4j para testar chat com OpenAI, Ollama e RAG local por arquivos `.txt`.

## Visao geral

A aplicacao expoe endpoints HTTP para:
- Chat com modelo OpenAI via configuracao padrao
- Chat com modelo OpenAI configurado no endpoint
- Prompt template estruturado
- Geracao de receita (structured prompt)
- Geracao de imagem com OpenAI
- Chat local com Ollama
- Chat com RAG usando documentos de `src/main/resources/rag`

## Tecnologias

- Java 25
- Spring Boot 4.0.4
- Maven Wrapper (`./mvnw`)
- LangChain4j 0.29.1

## Pre-requisitos

- JDK 25 instalado
- Bash (Linux/macOS) ou terminal equivalente
- Chave da OpenAI (para endpoints OpenAI e RAG)
- Ollama local (opcional, apenas para `/chatollama`)

## Configuracao

Arquivo principal: `src/main/resources/application.properties`

```properties
server.port=8000
spring.application.name=langchaindemo
langchain4j.open-ai.chat-model.api-key=${OPENAI_KEY}
app.rag.path=rag
```

Defina a variavel de ambiente antes de subir:

```bash
export OPENAI_KEY="sua_chave_openai"
```

## Como executar

```bash
./mvnw spring-boot:run
```

Aplicacao sobe em `http://localhost:8000`.

## Endpoints

### 1) POST `/chat/default-config`
Usa o `ChatLanguageModel` configurado pelo starter do LangChain4j.

```bash
curl -X POST "http://localhost:8000/chat/default-config" \
  -H "Content-Type: application/json" \
  -d '{"message":"Explique Java em uma frase"}'
```

Resposta esperada: texto simples.

### 2) POST `/chat`
Cria um `OpenAiChatModel` no endpoint com `gpt-4o-mini` e `temperature=0.5`.

```bash
curl -X POST "http://localhost:8000/chat" \
  -H "Content-Type: application/json" \
  -d '{"message":"Me de 3 ideias de projeto com IA"}'
```

Resposta esperada: texto simples.

### 3) POST `/template`
Usa `PromptTemplate` para responder como mecanico em linguagem simples.

```bash
curl -X POST "http://localhost:8000/template" \
  -H "Content-Type: application/json" \
  -d '{"message":"Meu carro esta vibrando ao frear"}'
```

Resposta esperada: texto simples no estilo solicitado pelo template.

### 4) GET `/receita`
Gera receita via structured prompt com ingredientes fixos.

```bash
curl -X GET "http://localhost:8000/receita"
```

Resposta esperada: texto com receita estruturada.

### 5) POST `/image`
Gera imagem via modelo da OpenAI (`dall-e`) e retorna URL.

```bash
curl -X POST "http://localhost:8000/image" \
  -H "Content-Type: application/json" \
  -d '{"message":"Um robo lendo livro em estilo aquarela"}'
```

Resposta esperada: URL da imagem gerada.

### 6) POST `/chatollama`
Usa Ollama local (`llama3.2` em `http://localhost:11434`).

```bash
curl -X POST "http://localhost:8000/chatollama" \
  -H "Content-Type: application/json" \
  -d '{"message":"Resuma o que e RAG"}'
```

Resposta esperada: texto simples.

### 7) POST `/ragchat`
Usa Assistant com recuperacao semantica baseada em arquivos `.txt` locais.

```bash
curl -X POST "http://localhost:8000/ragchat" \
  -H "Content-Type: application/json" \
  -d '{"message":"Qual a experiencia profissional descrita nos documentos?"}'
```

Resposta esperada: texto com base nos documentos do RAG (quando houver contexto relevante).

## Como funciona o RAG nesta versao

1. A aplicacao procura arquivos `.txt` em `classpath*:${app.rag.path}/**/*.txt`.
2. Cada arquivo valido vira um `Document` com metadados (nome e origem).
3. Os documentos sao ingeridos em um `InMemoryEmbeddingStore`.
4. O `ContentRetriever` busca trechos semanticamente relevantes para a pergunta.
5. O Assistant responde usando o contexto recuperado.

### Alimentando a base RAG

Coloque arquivos `.txt` em:
- `src/main/resources/rag`
- ou subpastas, por exemplo: `src/main/resources/rag/cv/perfil.txt`

Exemplo:

```text
src/main/resources/rag/Curriculo.txt
src/main/resources/rag/projetos/ProjetoA.txt
```

Ao iniciar a app, os `.txt` sao lidos automaticamente. Se nao houver arquivos validos, a app continua funcionando e o endpoint `/ragchat` roda sem contexto de RAG.

## Rodando testes

```bash
./mvnw clean test
```

## Estrutura principal

- `src/main/java/br/com/isiflix/ai/langchaindemo/web/controller` - endpoints REST
- `src/main/java/br/com/isiflix/ai/langchaindemo/infrastructure/rag` - configuracao de RAG
- `src/main/java/br/com/isiflix/ai/langchaindemo/application` - DTOs, prompt e contrato do assistant
- `src/main/resources/rag` - base documental do RAG

