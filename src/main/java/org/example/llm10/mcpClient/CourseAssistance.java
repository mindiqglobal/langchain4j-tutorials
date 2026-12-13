package org.example.llm10.mcpClient;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CourseAssistance {

    @SystemMessage("You are a helpful course assistant. Use the available MCP tools to answer questions about courses prices and duration don't invent  course information.")
    @UserMessage("{{message}}")
    String chat(@V("message") String message);
}
