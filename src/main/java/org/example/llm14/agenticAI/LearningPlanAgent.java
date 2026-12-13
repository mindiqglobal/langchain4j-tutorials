package org.example.llm14.agenticAI;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface LearningPlanAgent {
    @Agent(description = "Creates a learning plan.",
            outputKey = "learningPlan")
    @UserMessage("""
            You are technical learning plan creator.
            Course recommendation: {{recommendation}}
            Create a simple 4-week learning plan.
            Include the main topic for each week.
            keep the answer concise.
    """)
    String createPlan(@V("recommendation") String recommendation);
}
