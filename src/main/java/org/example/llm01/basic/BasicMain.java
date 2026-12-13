package org.example.llm01.basic;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class BasicMain {
    public static void main(String[] args) throws IOException, InterruptedException {
        String apiKey = System.getenv("DEEPSEEKAI_API_KEY");

        String requestBody = """
                {
                  "model": "deepseek-flash",
                  "messages": [
                    {
                      "role": "system",
                      "content": "You are a helpful AI assistant."
                    },
                    {
                      "role": "user",
                      "content": "Explain Java in one sentence?"
                    }
                  ],
                  "stream": false
                }
                """;

        HttpClient httpClient = HttpClient.newHttpClient();
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.deepseek.com/v1/chat/completions"))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
        HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("Response body: " + httpResponse.body());
    }
}