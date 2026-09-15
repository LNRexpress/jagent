package com.nightsky.jagent;

import com.nightsky.jagent.assistant.Assistant;

import static com.nightsky.jagent.support.SystemSupport.printThoughts;
import static com.nightsky.jagent.support.SystemSupport.printf;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class NonInteractiveConversation implements ConversationCommand {

    private Assistant assistant;

    private String prompt;

    public NonInteractiveConversation(Assistant assistant, String prompt) {
        this.assistant = assistant;
        this.prompt = prompt;
    }

    public void execute() {
        printThoughts("Working...");
        var answer = assistant.chat(prompt);

        if (isNotBlank(answer)) {
            printf("%s%n", answer);
        }
    }

}
