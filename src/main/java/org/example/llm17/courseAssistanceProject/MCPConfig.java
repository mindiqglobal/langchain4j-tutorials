package org.example.llm17.courseAssistanceProject;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.example.llm10.mcpClient.CourseAssistance;
import org.example.llm18.rag.inMemory.RAGConfig;

import java.util.List;

import static org.example.llm10.mcpClient.MCPClientMain.MCP_SERVER_JAR_PATH;

public class MCPConfig {
    public static OpenAiChatModel createModel() {
        return OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();
    }

    public static McpClient createClient() {
        McpTransport transport = StdioMcpTransport.builder()
                .command(List.of("java", "-jar", MCP_SERVER_JAR_PATH))
                .logEvents(true)
                .build();

        return DefaultMcpClient.builder()
                .key("CourseServer")
                .transport(transport)
                .build();
    }

    public static McpToolProvider createToolProvider(McpClient mcpClient) {
        return McpToolProvider.builder()
                .mcpClients(mcpClient)
                .build();
    }
}