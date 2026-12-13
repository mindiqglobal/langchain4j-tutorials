package org.example.llm17.courseAssistanceProject;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface LearningPlanAgent {
    @Agent(description = "Create a four week learning plan for a technical topic",
            outputKey = "learningPlan")
    @UserMessage("""
            You are technical learning plan creator.
            Student Request: {{request}}
            Create a practical four-week learning plan.
            For each week include:
             - Main Topic
             - Practice activity
            Keep the concise.
            """)
    String createPlan(@V("request") String request);
}
