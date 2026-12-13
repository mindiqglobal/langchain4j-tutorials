package org.example.llm06.streaming;

import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;

import java.util.concurrent.CountDownLatch;

public class StreamingCallback implements StreamingChatResponseHandler {

    private CountDownLatch latch;

    public StreamingCallback(CountDownLatch latch) {
        this.latch = latch;
    }

    @Override
    public void onPartialResponse(String partialResponse) {
        System.out.print(partialResponse);
    }

    @Override
    public void onCompleteResponse(ChatResponse completeResponse) {
        System.out.println("\n\nComplete response: " + completeResponse.tokenUsage().totalTokenCount() + " tokens used(input: " + completeResponse.tokenUsage().inputTokenCount() + ", output: " + completeResponse.tokenUsage().outputTokenCount() + ")");
        latch.countDown();
    }

    @Override
    public void onError(Throwable error) {
        System.err.println("\n\nError occurred during streaming: " + error.getMessage());
        latch.countDown();
    }
}