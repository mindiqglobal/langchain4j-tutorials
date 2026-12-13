package org.example.llm17.courseAssistanceProject;

import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.model.openai.OpenAiChatModel;

public class CourseSupportService implements AutoCloseable {

    private final McpClient mcpClient;
    private final CourseSupportSupervisor supervisor;

    public CourseSupportService(){
        OpenAiChatModel model = MCPConfig.createModel();
        mcpClient = MCPConfig.createClient();
        McpToolProvider toolProvider = MCPConfig.createToolProvider(mcpClient);

        CourseAdvisorAgent advisoryAgent = AgenticServices.agentBuilder(CourseAdvisorAgent.class)
                .chatModel(model).toolProvider(toolProvider).build();

        LearningPlanAgent planAgent = AgenticServices.agentBuilder(LearningPlanAgent.class)
                .chatModel(model).toolProvider(toolProvider).build();

        CourseInfoAgent infoAgent = AgenticServices.agentBuilder(CourseInfoAgent.class)
                .chatModel(model).toolProvider(toolProvider).build();

        supervisor = AgenticServices.supervisorBuilder(CourseSupportSupervisor.class)
                .chatModel(model).subAgents(advisoryAgent, planAgent, infoAgent).build();

    }

    public String ask(String question){
        return supervisor.handle(question);
    }

    public void closeConnection(){
        try {
            mcpClient.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to close MCP client", e);
        }
    }

    @Override
    public void close() throws Exception {
        closeConnection();
    }
}