package org.example.llm13.AiAgent;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.example.llm18.rag.inMemory.RAGConfig;

public class AIAgentMain {
    public static void main(String[] args) {
        OpenAiChatModel chatMode = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();

        CourseDescriptionAgent agent = AgenticServices.agentBuilder(CourseDescriptionAgent.class)
                .chatModel(chatMode)
                .build();

        String description = agent.generateCourseDescription("Java Programming", "Completely Beginners");

        System.out.println(description);
    }
}
