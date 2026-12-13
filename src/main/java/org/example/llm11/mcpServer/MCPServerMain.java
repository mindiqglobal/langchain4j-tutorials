package org.example.llm11.mcpServer;

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public class MCPServerMain {

    public static void main(String[] args) throws InterruptedException {
        CourseServices courseServices = new CourseServices();

        StdioServerTransportProvider transport = new StdioServerTransportProvider(McpJsonDefaults.getMapper());

        var server = McpServer.sync(transport)
                .serverInfo("course-mcp-server", "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder().tools(true).build())
                .build();

        Map<String, Object> properties = Map.of("courseName", Map.of("type","string", "description", "Name of the course"));

        Map<String, Object> courseSchema = Map.of("type","object", "properties", properties, "required", List.of("courseName"));
        Map<String, Object> emptySchema = Map.of("type","object", "properties", Map.of());

        var listCourseTool = McpServerFeatures.SyncToolSpecification.builder()
                .tool(McpSchema.Tool
                        .builder("listCourses", emptySchema).description("List all available courses").build())
                .callHandler((exchange, request) -> result(courseServices.listCourses()))
                .build();

        var coursePriceTool = McpServerFeatures.SyncToolSpecification.builder()
                .tool(McpSchema.Tool
                        .builder("getCoursePrices", courseSchema).description("Get the prices of courses").build())
                .callHandler((exchange, request) -> result(courseServices.getCoursePrices((String)request.arguments().get("courseName"))))
                .build();

        var courseDurationTool = McpServerFeatures.SyncToolSpecification.builder()
                .tool(McpSchema.Tool
                        .builder("getCourseDuration", courseSchema).description("Get the Duration of courses").build())
                .callHandler(
                        (exchange, request) -> result(courseServices.getCourseDuration((String)request.arguments().get("courseName"))))
                .build();

        server.addTool(listCourseTool);
        server.addTool(coursePriceTool);
        server.addTool(courseDurationTool);

        System.err.println("MCP Server is running. Press Ctrl+C to stop.");
        new CountDownLatch(1).await(); // Keep the server running
    }

    private static McpSchema.CallToolResult result(String text){
        return McpSchema.CallToolResult.builder()
                .content(List.of(new McpSchema.TextContent(text)))
                .build();
    }
}
