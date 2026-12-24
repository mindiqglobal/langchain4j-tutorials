package org.example.llm05.structuredOutput;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.example.llm18.rag.inMemory.RAGConfig;

public class StructureOutputMain {
    public static void main(String[] args) {

        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();

        String prompt="I am Shadab Ansari and I am a software engineer. I have 12 years of experience in Java, Spring Boot, Microservices, and cloud technologies like AWS and Azure.";

        EmployeeDto employeeDto = AiServices.create(EmployeeAssistance.class, model).extractEmployee(prompt);
        System.out.println("Name: " + employeeDto.name());
        System.out.println("Role: " + employeeDto.role());
        System.out.println("Experience: " + employeeDto.experience());
        System.out.println("Skills: " + employeeDto.skills());
    }
}
