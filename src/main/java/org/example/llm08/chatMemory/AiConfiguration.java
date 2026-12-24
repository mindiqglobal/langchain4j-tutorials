package org.example.llm08.chatMemory;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.example.llm18.rag.inMemory.RAGConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class AiConfiguration {

    @Bean
    public OpenAiChatModel chatModel() {
        return OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();
    }

    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        return memoryId ->
                MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(10)
                        .build();
    }
}