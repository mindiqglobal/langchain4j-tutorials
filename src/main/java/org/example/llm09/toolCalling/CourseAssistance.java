package org.example.llm09.toolCalling;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface CourseAssistance {

    @SystemMessage("You are a helpful assistant that provides course details based on the course name provided by the user.")
    @UserMessage("{{message}}")
    String provideCourseDetails(@MemoryId String memoryId, @V("message") String message);
}
