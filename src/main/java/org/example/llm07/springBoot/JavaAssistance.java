package org.example.llm07.springBoot;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface JavaAssistance {

    @SystemMessage(value = "You are a Senior Java Assistant explain the concept in bullet points and in 3 lines only and each can be maximum of 100 characters.")
    @UserMessage(value = "Explain the following Java concept: {{message}}")
    String explain(@V("message") String message);
}
