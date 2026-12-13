package org.example.llm08.chatMemory;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface JavaAssistanceChatMemory {

    @SystemMessage(value = "Answer only in the context of the conversation and answer should be within 50 characters.")
    @UserMessage(value = "{{message}}")
    String chat(@MemoryId String memoryId, @V("message") String message);
}
