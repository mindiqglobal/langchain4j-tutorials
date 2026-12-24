package org.example.llm07.springBoot;

import dev.langchain4j.model.openai.OpenAiChatModel;
import org.example.llm18.rag.inMemory.RAGConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class AiConfiguration {

    @Bean
    public OpenAiChatModel openAiChatModel() {
        return OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();
    }
}
