package org.example.llm17.courseAssistanceProject;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface CourseInfoAgent {

    @Agent(description = """
            Retrieves available courses, course prices and course duration
            using MCP tools. Use this agent for factual course information""",
            outputKey = "courseInfo")
    @UserMessage("""
            You are a course information assistance.
            Student request: {{request}}
            You have an access to MCP tools for
             - Listing courses
             - Finding course prices
             - Finding course duration
             Use the relevant tool to answer the request.
             Never invent course names, price or durations.
             If information is unavailable, say so clearly.""")
    String getCourseInfo(@V("request") String request);
}
