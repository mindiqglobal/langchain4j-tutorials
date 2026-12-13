package org.example.llm03.aiService;

import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

public class AiServiceMain {
    public static void main(String[] args) {

        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(1.0)
                .maxCompletionTokens(40)
                .build();

         ChatResponse response = AiServices.builder(JavaAssistance.class).chatModel(model).build()
                .chat("Dependency Injection");

        System.out.println(response);
    }
}
