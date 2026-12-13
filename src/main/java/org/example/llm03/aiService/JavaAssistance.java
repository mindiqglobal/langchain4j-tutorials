package org.example.llm03.aiService;

import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface JavaAssistance {

    @SystemMessage("You are a Java assistant. use examples to answer questions about Java programming.")
    @UserMessage("What is {{message}} in 100 characters only.")
    ChatResponse chat(@V("message") String message);
}
