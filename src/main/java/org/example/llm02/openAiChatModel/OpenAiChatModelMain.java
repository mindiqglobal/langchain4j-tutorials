package org.example.llm02.openAiChatModel;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

public class OpenAiChatModelMain {
    public static void main(String[] args) {

        //SystemMessage systemMessage =  SystemMessage.systemMessage("You are a Java assistant. use examples to answer questions about Java programming.");
        SystemMessage systemMessage =  SystemMessage.systemMessage("You are a Java assistant and explain in one line.");
        UserMessage userMessage = UserMessage.userMessage("Explain Java.");

        ChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("DEEPSEEKAI_API_KEY")) //The API key for authenticating with the DeepSeek API
                .baseUrl(System.getenv("DEEPSEEKAI_BASE_URL")) //The base URL for the DeepSeek API
                .modelName(System.getenv("DEEPSEEKAI_MODEL_NAME")) //The model name to use for generating responses
                .temperature(0.0) //Controls the randomness of the model's output. A temperature of 0.0 means the model will always choose the most likely next token, resulting in more deterministic and focused responses.
                .maxCompletionTokens(40) //Maximum token that can be utilized in the response
                .build();

        String response = model.chat(systemMessage, userMessage).aiMessage().text();
        System.out.println("Response: " + response);
    }
}