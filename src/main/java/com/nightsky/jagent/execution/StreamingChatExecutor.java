package com.nightsky.jagent.execution;

import com.nightsky.jagent.assistant.StreamingAssistant;
import com.nightsky.jagent.io.OutputRenderer;

import java.util.concurrent.CountDownLatch;

public class StreamingChatExecutor implements ChatExecutor {

    private final StreamingAssistant assistant;

    public StreamingChatExecutor(StreamingAssistant assistant) {
        this.assistant = assistant;
    }

    @Override
    public void execute(String prompt, OutputRenderer renderer) {
        // The latch is used to signal the completion of the model's response
        CountDownLatch latch = new CountDownLatch(1);

        // Using StringBuffer for thread safety
        StringBuffer responseBuffer = new StringBuffer();

        assistant.prompt(prompt)
            .onPartialResponse(responseBuffer::append)
            .onPartialThinking((thoughts) -> renderer.renderPartialThoughts(thoughts.text()))
            .onCompleteResponse(chatResponse -> {
                renderer.renderText("%s%n", "");
                latch.countDown();
            })
            .onError(error -> {
                renderer.renderError(error);
                latch.countDown();
            })
            .start();

        awaitCompletion(latch, renderer);
        renderer.renderResponse(responseBuffer.toString());
    }

    private void awaitCompletion(CountDownLatch latch, OutputRenderer renderer) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            renderer.renderError(e);
        }
    }

}
