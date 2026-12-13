package org.example.llm10.mcpClient;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface FileAssistance {

    @SystemMessage("You are a helpful file assistant. Use the available file system tools when user ask for the local files. Never invent file content")
    @UserMessage("{{it}}")
    String chat(String message);
}
