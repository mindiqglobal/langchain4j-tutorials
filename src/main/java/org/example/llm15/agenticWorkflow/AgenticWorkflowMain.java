package org.example.llm15.agenticWorkflow;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.example.llm18.rag.inMemory.RAGConfig;

public class AgenticWorkflowMain {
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

        LearningPlanAgent planAgent = AgenticServices.agentBuilder(LearningPlanAgent.class)
                .chatModel(chatModel)
                .build();

        CourseWorkflows workflows = AgenticServices.sequenceBuilder(CourseWorkflows.class)
                .subAgents(advisorAgent, planAgent)
                .outputKey("learningPlan")
                .build();

        String response = workflows.createPlan("I know basics of java and OOPs concepts and I am beginner.");
        System.out.println(response);

    }
}
