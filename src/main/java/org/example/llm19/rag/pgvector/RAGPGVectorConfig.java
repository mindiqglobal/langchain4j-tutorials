package org.example.llm19.rag.pgvector;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.IngestionResult;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.example.llm18.rag.inMemory.RAGConfig;

import java.nio.file.Files;
import java.sql.*;

public class RAGPGVectorConfig {
    public static final String HOST = env("PGVECTOR_HOST", "localhost");
    public static final int PORT = Integer.parseInt(env("PGVECTOR_PORT", "5432"));
    public static final String DATABASE = env("PGVECTOR_DATABASE", "ragdb");
    public static final String USER = env("PGVECTOR_USER", "rag");
    public static final String PASSWORD = env("PGVECTOR_PASSWORD", "rag");
    public static final String TABLE = env("PGVECTOR_TABLE", "pdf_chunks");
    public static final int VECTOR_DIMENSION = Integer.parseInt(env("PGVECTOR_DIMENSION", "384"));
    public static final String JDBC_URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DATABASE;

    public static EmbeddingStore<TextSegment> create() {
        return PgVectorEmbeddingStore.builder()
                .host(HOST).port(PORT).database(DATABASE).user(USER).password(PASSWORD).table(TABLE)
                .dimension(VECTOR_DIMENSION).createTable(true).dropTableFirst(false).build();
    }

    /** How many chunks are already stored? Used to skip re-indexing the PDF. */
    public static long countRows() {
        String sql = "SELECT count(*) FROM " + TABLE;
        try (Connection c = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not query table " + TABLE, e);
        }
    }

    public static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    public static EmbeddingStore<TextSegment> loadPgVectorEmbeddingStore() {
        // 1. create embedding store backed by pgvector
        EmbeddingStore<TextSegment> store = PgVectorEmbeddingStore.builder()
                .host(HOST).port(PORT).database(DATABASE).user(USER).password(PASSWORD).table(TABLE)
                .dimension(VECTOR_DIMENSION).createTable(true).dropTableFirst(false).build();

        // 2. If the embedding store was pgvector-backed and already has rows, skip re-indexing the PDF.
        if (countRows() > 0)
            return store;

        // 3. LOAD + PARSE: read the PDF and extract its text into a Document
        Document document = RAGConfig.loadDocument();

        // 4. create document splitter
        DocumentSplitter splitter = DocumentSplitters.recursive(RAGConfig.CHUNK_SIZE, RAGConfig.CHUNK_OVERLAP);

        // 5. create embedding store ingestor
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(splitter)
                .embeddingModel(RAGConfig.EMBEDDING_MODEL)
                .embeddingStore(store)
                .build();

        ingestor.ingest(document);
        System.out.printf("Stored %d chunks in PostgreSQL table '%s'%n", countRows(), TABLE);
        return store;
    }
}