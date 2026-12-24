package org.example.llm18.rag.inMemory;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;

import java.util.Scanner;

public class RAGInMemoryMain {

    public static void main(String[] args) {
        EmbeddingStore<TextSegment> store = RAGConfig.createInMemoryEmbeddingStore();

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();

        // --- Retriever: knows how to find relevant chunks for a question ---
        ContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(store)
                .embeddingModel(RAGConfig.EMBEDDING_MODEL)
                .maxResults(RAGConfig.TOP_K)
                .minScore(RAGConfig.MIN_SCORE)
                .build();

        // --- Wire everything together ---
        PdfAssistant assistant = AiServices.builder(PdfAssistant.class)
                .chatModel(chatModel)
                .contentRetriever(retriever)                                // <- this line makes it RAG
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
