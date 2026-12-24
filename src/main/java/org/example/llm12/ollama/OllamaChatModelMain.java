package org.example.llm12.ollama;

import dev.langchain4j.model.ollama.OllamaChatModel;
import org.example.llm18.rag.inMemory.RAGConfig;

public class OllamaChatModelMain {
    public static void main(String[] args) {
        OllamaChatModel chatModel = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("mistral:latest")
                .temperature(RAGConfig.TEMPERATURE)
                .build();

        String response = chatModel.chat("Tell me about the Java and AI in 100 characters.");
        System.out.println(response);
    }
}