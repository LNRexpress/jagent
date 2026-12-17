package com.nightsky.jagent;

import com.nightsky.jagent.assistant.Assistant;
import com.nightsky.jagent.support.Console;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class NonInteractiveConversation implements ConversationCommand {

    private final Console console;

    private Assistant assistant;

    private String prompt;

    public NonInteractiveConversation(Assistant assistant, String prompt, Console console) {
        this.assistant = assistant;
        this.prompt = prompt;
        this.console = console;
    }

    public void execute() {
        var response = assistant.prompt(prompt);

        if (isNotBlank(response)) {
            console.printf("%s%n", response);
        }
    }

}
