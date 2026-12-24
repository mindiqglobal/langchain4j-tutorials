package org.example.llm18.rag.inMemory;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * All tunable settings in one place.
 *
 * Beginner tip: keeping "magic numbers" in a single config class makes it easy
 * to experiment (e.g. change chunk size) without hunting through the code.
 */
public final class RAGConfig {

    // The PDF we want to ask questions about.
    public static final Path PDF_PATH = Path.of("src/main/resources/LangChain4j_Interactive_Learning_Guide.pdf");

    /** Where the embeddings are cached so we don't re-embed the PDF on every run. */
    public static final Path EMBEDDING_STORE_PATH = Path.of("target/embedding-store.json");

    /** Max characters per chunk. Small enough to be specific, big enough to keep context. */
    public static final int CHUNK_SIZE = 800;

    /** Characters shared between neighbouring chunks so sentences aren't cut in half. */
    public static final int CHUNK_OVERLAP = 150;

    /** How many chunks to retrieve for each question. */
    public static final int TOP_K = 5;

    /**
     * Chunks with a similarity score below this are treated as "not relevant" (0..1).
     * Tuned with RetrievalDemo: on-topic questions scored 0.64-0.73,
     * off-topic ones ("capital of France?") at most 0.59. Re-tune if you change the PDF.
     */
    public static final double MIN_SCORE = 0.62;

    /** Upper limit for the length of an answer, in tokens. */
    //public static final int MAX_TOKENS = 4096;

    /** Low temperature = answers stick closely to the retrieved text. */
    public static final double TEMPERATURE = 0.2;

    /** The embedding model used to create vector representations of the text. */
    public static final EmbeddingModel EMBEDDING_MODEL = new AllMiniLmL6V2EmbeddingModel();

    // Remembers follow-ups
    public static final MessageWindowChatMemory CHAT_MEMORY = MessageWindowChatMemory.withMaxMessages(10);
    /**
     * Returns an embedding store filled with the PDF's chunks.
     * The result is cached on disk; delete target/embedding-store.json to rebuild it.
     */
    public static InMemoryEmbeddingStore<TextSegment> createInMemoryEmbeddingStore() {
        // 1. If the embedding store was cached on disk, load it instead of re-embedding the PDF.
        if (Files.exists(EMBEDDING_STORE_PATH))
            return InMemoryEmbeddingStore.fromFile(EMBEDDING_STORE_PATH);

        // 2. LOAD + PARSE: read the PDF and extract its text into a Document
        Document document = loadDocument();

        // 3. SPLIT: break the long text into small overlapping chunks. "recursive" tries paragraphs first, then lines, then sentences, then words.
        List<TextSegment> segments = splitDocument(document);

        // 4. EMBED: turn every chunk into a vector (a list of 384 numbers that captures meaning)
        List<Embedding> embeddings = EMBEDDING_MODEL.embedAll(segments).content();

        // 5. STORE: keep vectors + original text together so we can search them later
        InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();
        store.addAll(embeddings, segments);

        store.serializeToFile(EMBEDDING_STORE_PATH);
        System.out.println("Saved embeddings to " + EMBEDDING_STORE_PATH);
        return store;
    }

    public static Document loadDocument() {
        if (!Files.exists(PDF_PATH))
            throw new IllegalStateException("PDF not found: " + PDF_PATH.toAbsolutePath());

        Document document = FileSystemDocumentLoader.loadDocument(PDF_PATH, new ApachePdfBoxDocumentParser());
        System.out.printf("Loaded PDF: %,d characters%n", document.text().length());
        return document;
    }

    public static List<TextSegment> splitDocument(Document document) {
        DocumentSplitter splitter = DocumentSplitters.recursive(CHUNK_SIZE, CHUNK_OVERLAP);
        List<TextSegment> segments = splitter.split(document);
        System.out.printf("Split into %d chunks%n", segments.size());
        return segments;
    }
}