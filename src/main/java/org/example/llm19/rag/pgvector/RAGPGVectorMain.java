package org.example.llm19.rag.pgvector;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.example.llm18.rag.inMemory.RAGConfig;

import java.util.Scanner;

public class RAGPGVectorMain {

    public static void main(String[] args) {
        // --- Indexing: PDF -> chunks -> vectors -> PostgreSQL (first run only) ---
        EmbeddingStore<TextSegment> store = RAGPGVectorConfig.loadPgVectorEmbeddingStore();

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();

        // --- Retriever: embeds the question, then runs a similarity search in PostgreSQL ---
        ContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store)
                .embeddingModel(RAGConfig.EMBEDDING_MODEL)
                .maxResults(RAGConfig.TOP_K)
                .minScore(RAGConfig.MIN_SCORE)
                .build();

        PdfAssistant assistant = AiServices.builder(PdfAssistant.class)
                .chatModel(chatModel)
                .contentRetriever(retriever)
                .chatMemory(RAGConfig.CHAT_MEMORY)
                .build();

        Scanner scanner = new Scanner(System.in);
        System.out.println("\nAsk about the PDF (type 'exit' to quit).");
        while (true) {
            System.out.print("\nYou: ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) break;
            if (!input.isEmpty()) System.out.println("\nAssistant: " + assistant.chat(input));
        }
    }
}
