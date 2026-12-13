package org.example.llm05.structuredOutput;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface EmployeeAssistance {

    @UserMessage("Extract employee details from the following message: {{message}}.")
    EmployeeDto extractEmployee(@V("message") String message);
}
