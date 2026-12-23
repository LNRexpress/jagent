package com.nightsky.jagent.execution;

import com.nightsky.jagent.assistant.Assistant;
import com.nightsky.jagent.io.OutputRenderer;

public class BlockingChatExecutor implements ChatExecutor {

    private final Assistant assistant;

    public BlockingChatExecutor(Assistant assistant) {
        this.assistant = assistant;
    }

    @Override
    public void execute(String prompt, OutputRenderer renderer) {
        try {
            String response = assistant.prompt(prompt);
            renderer.renderResponse(response);
        } catch (Exception e) {
            renderer.renderError(e);
        }
    }

}
