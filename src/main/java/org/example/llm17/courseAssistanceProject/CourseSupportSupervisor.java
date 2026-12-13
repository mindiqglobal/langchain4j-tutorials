package org.example.llm17.courseAssistanceProject;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.V;

public interface CourseSupportSupervisor {
    @Agent
    String handle(@V("request") String request);
}
