package org.example.llm09.toolCalling;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class LLMTools {

    @Tool("Use this function to get the Course Duration")
    public String getCourseDuration(String courseName) {
        System.out.println("Getting course duration for: " + courseName);

        if("python".equalsIgnoreCase(courseName))
            return "Course Duration: 1 Months";

        if("java".equalsIgnoreCase(courseName))
            return "Course Duration: 2 Months";

        return "Course Duration: Not found";
    }

    @Tool("Use this function to get the Course price")
    public Integer getCoursePrice(String courseName) {
        System.out.println("Getting course price for: " + courseName);

        if("python".equalsIgnoreCase(courseName))
            return 10000;

        if("java".equalsIgnoreCase(courseName))
            return 20000;

        return null;
    }
}
