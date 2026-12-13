package org.example.llm12.ollama;

import dev.langchain4j.model.ollama.OllamaChatModel;

public class OllamaChatModelMain {
    public static void main(String[] args) {
        OllamaChatModel chatModel = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("mistral:latest")
                .temperature(0.7)
                .build();

        String response = chatModel.chat("Tell me about the Java and AI in 100 characters.");
        System.out.println(response);
    }
}