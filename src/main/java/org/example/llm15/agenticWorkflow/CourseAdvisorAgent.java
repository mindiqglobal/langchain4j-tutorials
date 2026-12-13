package org.example.llm15.agenticWorkflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CourseAdvisorAgent {

    @Agent(description = "Recommend the next technical course.",
            outputKey = "recommendation")
    @UserMessage("""
            You are technical course advisor.
            Student background: {{background}}
            Recommend ONE suitable topic to learn next.
            Explain your recommendation in 2 sentences.
    """)
    String recommend(String background);
}
