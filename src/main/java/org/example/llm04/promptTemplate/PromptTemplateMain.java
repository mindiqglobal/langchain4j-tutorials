package org.example.llm04.promptTemplate;

import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.example.llm18.rag.inMemory.RAGConfig;

import java.util.Map;

public class PromptTemplateMain {
    public static void main(String[] args) {

        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY"))
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL"))
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME"))
                .temperature(RAGConfig.TEMPERATURE)
                .maxCompletionTokens(RAGConfig.MAX_TOKENS)
                .build();

        PromptTemplate template = PromptTemplate.from("Explain {{topic}} to a {{level}} developer within 200 characters only.");
        Prompt prompt = template.apply(Map.of("topic", "Dependency Injection", "level", "junior"));

        System.out.println("Prompt: " + prompt.text());
        System.out.println("Answer: " + model.chat(prompt.text()));
    }
}
