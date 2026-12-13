package org.example.llm15.agenticWorkflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CourseWorkflows {
    @Agent
    String createPlan(@V("background") String message);

}