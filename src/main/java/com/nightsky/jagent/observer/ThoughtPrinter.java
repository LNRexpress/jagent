package com.nightsky.jagent.observer;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;

import static com.nightsky.jagent.support.SystemSupport.printThoughts;

public class ThoughtPrinter implements ChatMessageObserver {

    @Override
    public void update(ChatMessage message) {
        if (!(message instanceof AiMessage)) {
            return;
        }

        AiMessage msg = (AiMessage) message;
        String thoughts = msg.thinking();

        printThoughts(thoughts);
    }

}
