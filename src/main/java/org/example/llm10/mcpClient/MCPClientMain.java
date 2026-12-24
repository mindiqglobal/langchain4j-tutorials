package org.example.llm10.mcpClient;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.example.llm18.rag.inMemory.RAGConfig;

import java.util.List;

public class MCPClientMain {

    public static String MCP_SERVER_JAR_PATH = "C:\\Shadab\\workspace\\langchain4j-beginner\\target\\langchain4j-beginner-1.0-SNAPSHOT.jar";

    public static void main(String[] args) {

        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();

        /*McpTransport transport = StdioMcpTransport.builder()
                .command(List.of("cmd", "/c",
                        "npx", "-y",
                        "@modelcontextprotocol/server-filesystem@2.4.0",
                        "--readonly",
                        "C:\\Shadab\\personal\\interview"))
                .logEvents(true)
                .build();*/

        McpTransport transport = StdioMcpTransport.builder()
                .command(List.of("java", "-jar", MCP_SERVER_JAR_PATH))
                .logEvents(true)
                .build();

        McpClient client = DefaultMcpClient.builder()
                .key("file system")
                .transport(transport)
                .build();

        McpToolProvider toolProvider = McpToolProvider.builder()
                .mcpClients(client)
                .build();

        /*FileAssistance assistance = AiServices.builder(FileAssistance.class)
                .chatModel(model)
                .toolProvider(toolProvider)
                .build();*/

        CourseAssistance assistance = AiServices.builder(CourseAssistance.class)
                .chatModel(model)
                .toolProvider(toolProvider)
                .build();

        String response = assistance.chat("Please share the list of all course that you provide along with duration and prices.");
        //String response = assistance.chat("Please share the list of all files.");
        //String response = assistance.chat("Please share the command to insert the data in employee table based on mysql_Interview file.");
        System.out.println(response);

    }
}
