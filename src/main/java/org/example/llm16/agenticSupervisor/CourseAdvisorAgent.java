package org.example.llm16.agenticSupervisor;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;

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
