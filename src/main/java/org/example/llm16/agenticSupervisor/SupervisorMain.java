package org.example.llm16.agenticSupervisor;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.example.llm18.rag.inMemory.RAGConfig;

public class SupervisorMain {
    public static void main(String[] args) {
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();

        CourseAdvisorAgent advisorAgent = AgenticServices.agentBuilder(CourseAdvisorAgent.class)
                .chatModel(chatModel)
                .build();

        DirectLearningPlanAgent directPlanAgent = AgenticServices.agentBuilder(DirectLearningPlanAgent.class)
                .chatModel(chatModel)
                .build();

        CourseSupportAdvisor supervisorAgent = AgenticServices.supervisorBuilder(CourseSupportAdvisor.class)
                .chatModel(chatModel)
                .subAgents(advisorAgent, directPlanAgent)
                .build();

        //String response = supervisorAgent.handle("Please create a four week learning plan for spring boot.");
        String response = supervisorAgent.handle("I know java what should I learn next?");
        System.out.println(response);

    }
}
