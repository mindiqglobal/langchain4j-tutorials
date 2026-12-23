# Java RAG Example — "Chat with a PDF" using LangChain4j, LangGraph4j and DeepSeek

This project answers questions about `LangChain4j_Learning_Guide.pdf`.
You ask a question and the app finds the relevant parts of the PDF. An LLM (DeepSeek)
then writes the answer using only those parts.

Illustrative session (the chunk count and answer wording will vary):
```
You: How does chat memory work?
  [retrieve] searching for: How does chat memory work?
  [retrieve] relevant chunks: 4
Assistant: The guide recommends a *message window*: keep only the last N messages ...
```

---

## Part 1 — Concepts for beginners

### 1.1 Why not just ask the LLM?
An LLM only knows what it saw during training. It has never seen **your** PDF. If you ask it
about the PDF, it will guess, and guesses that sound confident but are wrong are called
**hallucinations**.

You can't paste a 300-page PDF into every question either, because that is slow and expensive and
can be too large. So we send **only the few paragraphs that matter** for each question.

### 1.2 RAG = Retrieval-Augmented Generation

| Letter | Meaning | In this project |
|---|---|---|
| **R**etrieval | Find the relevant text | Vector search in the embedding store |
| **A**ugmented | Add that text to the prompt | `<excerpts>...</excerpts>` + question |
| **G**eneration | The LLM writes the answer | DeepSeek via `ChatModel` |

RAG has **two phases**:

```
 PHASE 1: INDEXING (once)                                  PHASE 2: QUESTION TIME (every question)
 ┌─────┐  parse  ┌──────────┐ split ┌────────┐ embed ┌──────────────┐
 │ PDF │ ──────► │ Document │ ────► │ chunks │ ────► │ Embedding    │ ◄── search ── question vector
 └─────┘         └──────────┘       └────────┘       │ Store        │                   ▲ embed
                                                     └──────┬───────┘               question
                                                  top-5 chunks │
                                                            ▼
                                       prompt = instructions + chunks + question ──► DeepSeek ──► answer
```

### 1.3 The key building blocks

| Concept | What it is | Analogy | LangChain4j class |
|---|---|---|---|
| **Document** | The whole text extracted from the PDF | A book | `Document` |
| **Chunk / Segment** | A small piece (~800 chars) of the document | An index card | `TextSegment` |
| **Splitter** | Cuts a document into chunks, with overlap so sentences aren't cut in half | Scissors | `DocumentSplitters.recursive(...)` |
| **Embedding** | A list of numbers (here 384) that represents the *meaning* of a text. Similar meaning → nearby vectors | GPS coordinates for meaning | `Embedding` |
| **Embedding model** | Turns text into an embedding | A translator from words to coordinates | `AllMiniLmL6V2EmbeddingModel` (runs locally, free) |
| **Embedding store** | A database of (vector, chunk) pairs that you can search by similarity | A library catalogue | `InMemoryEmbeddingStore` |
| **Similarity score** | How close two vectors are (0–1, cosine similarity) | Distance on a map | `EmbeddingMatch.score()` |
| **Content retriever** | "Given a question, give me the best chunks" | A librarian | `EmbeddingStoreContentRetriever` |
| **Chat model (LLM)** | Generates the answer | The expert who reads the cards | `ChatModel` / `OpenAiChatModel` (pointed at DeepSeek) |
| **AI Service** | A Java interface that LangChain4j implements for you | A ready-made assistant | `AiServices.builder(...)` |

Why does search by meaning work? "How do I remember previous messages?" and "chat memory keeps a
window of recent messages" share almost no words, but their embeddings are close together.
Keyword search would miss that; vector search finds it.

### 1.4 What do LangChain4j and LangGraph4j each do?

- **LangChain4j** is the Java version of LangChain. It provides the **building blocks**: loaders,
  splitters, embedding models, stores, and LLM clients for OpenAI-compatible APIs (such as DeepSeek), Ollama and others, all
  behind common interfaces.
- **LangGraph4j** is the Java version of LangGraph. It lets you arrange those blocks as a **graph
  (workflow)** with **nodes** (steps), **edges** (what runs next), **conditional edges** (if/else)
  and **loops**, all sharing one **state** object.

Simple RAG is always `retrieve → generate`. Real apps need decisions, for example "nothing relevant
was found, so rephrase the query and search again, or politely say I don't know". A graph keeps
each step small and testable, and makes the flow easy to see.

---

## Part 2 — The project

```
java-rag-example/
├── pom.xml                                             # dependencies (Maven)
└── src/
    ├── main/java/org/example/llm18/rag/inMemory/
    │   ├── PdfAssistant.java                           # the main RAG service
    │   ├── RAGConfig.java                              # all settings (chunk size, top-K, model...)
    │   ├── RAGInMemoryMain.java                        # main app (runs the RAG)
    └── main/resources/LangChain4j_Learning_Guide.pdf   # tests the with PDF
```

---

## Part 3 — Step-by-step implementation

### Step 0 — Prerequisites
- Java 17+ (`java -version`), Maven 3.9+ (`mvn -v`)
- A DeepSeek API key from https://platform.deepseek.com

```bash
export DEEPSEEK_API_KEY=sk-...     # never hard-code or commit keys
```

Optional overrides (pass with `-D...` on the `mvn` command line):
- `-Ddeepseek.model=deepseek-reasoner` uses the slower "thinking" model (default: `deepseek-chat`)
- `-Ddeepseek.baseUrl=...` uses a different endpoint (default: `https://api.deepseek.com`)

### Step 1 — Create a Maven project and add dependencies
In `pom.xml`, the important parts are:

```xml
<!-- BOM: keeps every LangChain4j module on the same version -->
<dependency>
  <groupId>dev.langchain4j</groupId><artifactId>langchain4j-bom</artifactId>
  <version>1.13.0</version><type>pom</type><scope>import</scope>
</dependency>

<!-- then, without versions: -->
langchain4j                                  core: splitters, stores, AiServices
langchain4j-open-ai                          OpenAI-compatible client (used for DeepSeek)
langchain4j-document-parser-apache-pdfbox    PDF → text
langchain4j-embeddings-all-minilm-l6-v2      local embedding model
org.bsc.langgraph4j:langgraph4j-core:1.8.5   graphs/workflows
```

### Step 2 — Load and parse the PDF
```java
Document document = FileSystemDocumentLoader.loadDocument(
        Path.of("LangChain4j_Learning_Guide.pdf"),
        new ApachePdfBoxDocumentParser());
```

### Step 3 — Split into chunks
```java
DocumentSplitter splitter = DocumentSplitters.recursive(800, 150); // max chars, overlap
List<TextSegment> segments = splitter.split(document);              // this PDF → 32 chunks
```
*Recursive* means it tries to split on paragraphs first, then lines, sentences and words, so
chunks stay meaningful. **Overlap** repeats the last 150 characters in the next chunk, so an idea
that crosses a boundary still appears whole in one of them.

### Step 4 — Embed and store
```java
EmbeddingModel embeddingModel = new AllMiniLmL6V2EmbeddingModel();
List<Embedding> embeddings = embeddingModel.embedAll(segments).content();

InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();
store.addAll(embeddings, segments);
store.serializeToFile(Path.of("target/embedding-store.json"));   // cache for next run
```
> ⚠️ Use the **same** embedding model for the chunks and the questions. Vectors from
> different models can't be compared.

### Step 5 — Connect the LLM (DeepSeek)
DeepSeek's API is OpenAI-compatible, so we use LangChain4j's OpenAI client with DeepSeek's URL:
```java
ChatModel chatModel = OpenAiChatModel.builder()
        .baseUrl("https://api.deepseek.com")
        .apiKey(System.getenv("DEEPSEEK_API_KEY"))
        .modelName("deepseek-chat")
        .maxTokens(4096)
        .temperature(0.2)
        .build();
```
The rest of the code only depends on the `ChatModel` **interface**. To switch to another provider
(OpenAI, Ollama and so on), change this one method. This is the Dependency Inversion principle at work.

### Step 6 — RAG with an AI Service (the easiest way)
```java
interface PdfAssistant {
    @SystemMessage("Answer ONLY from the provided information. If it's not there, say so.")
    String chat(String question);
}

ContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
        .embeddingStore(store).embeddingModel(embeddingModel)
        .maxResults(5).minScore(0.62).build();

PdfAssistant assistant = AiServices.builder(PdfAssistant.class)
        .chatModel(chatModel)
        .contentRetriever(retriever)                              // ← this makes it RAG
        .chatMemory(MessageWindowChatMemory.withMaxMessages(10))  // follow-up questions work
        .build();

System.out.println(assistant.chat("What is an AI Service?"));
```
Run it: `mvn -q compile exec:java -Dexec.mainClass=com.example.rag.SimpleRagApp`

### Step 7 — Run the main app
```bash
mvn -q compile exec:java                                    # interactive
mvn -q compile exec:java -Dexec.args="What is MCP?"         # one question
```
Questions to try: *What is an AI Service? · How does chat memory work? · What are the security
rules for tool calling? · What is MCP? · What is a hallucination?*

### Step 8 — Test without spending money
```bash
mvn test
```
`RagGraphTest` swaps DeepSeek for a fake `ChatModel` and checks the routing:
- a relevant question goes `retrieve → generate`
- an irrelevant question goes `retrieve → rewrite → retrieve → fallback`

---

## Part 4 — Tips from a senior developer

1. **Debug retrieval first.** Most "the AI gave a bad answer" bugs are really "the wrong chunks
   were retrieved". Use `RetrievalDemo`.
2. **Tune chunk size, overlap, top-K and min score** with real questions. There are no universal
   values.
3. **Tell the model to stay grounded** ("answer ONLY from the excerpts") and give it a way out
   ("say you couldn't find it").
4. **Index once, query many times.** The embeddings are cached in `target/embedding-store.json`.
   If you change the PDF or the chunk settings, delete that file.
5. **Going to production:** replace `InMemoryEmbeddingStore` with pgvector, Elasticsearch, Qdrant
   or similar (LangChain4j has modules for each). Add per-user chat memory, timeouts, retries,
   input limits and logging of token usage. Keep API keys in a secrets manager.
6. **Next ideas:** show which page each answer came from (citations), add a "grade the chunks"
   node to the graph, use hybrid search (keywords + vectors), or wrap the app in a Spring Boot
   REST API.
