package org.example.llm17.courseAssistanceProject;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CourseAdvisorAgent {

    @Agent(description = "Recommend a technical course based on student background.",
            outputKey = "recommendation")
    @UserMessage("""
            You are technical course advisor.
            Student request: {{request}}
            Recommend ONE suitable technical topic based on student's experience.
            Explain your recommendation in 2 sentences.
            Don't invent course prices or availability
    """)
    String getCourseAdvisory(@V("request")String request);
}
