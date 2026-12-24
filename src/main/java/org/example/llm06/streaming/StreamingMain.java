package org.example.llm06.streaming;

import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import org.example.llm18.rag.inMemory.RAGConfig;

import java.util.concurrent.CountDownLatch;

public class StreamingMain {
    public static void main(String[] args) throws InterruptedException {

        OpenAiStreamingChatModel chatModel = OpenAiStreamingChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();

        CountDownLatch latch = new CountDownLatch(1);
        chatModel.chat("Explain Java in 40 lines.", new StreamingCallback(latch));

        latch.await();
    }
}