package com.nightsky.jagent.observer;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;

import com.nightsky.jagent.support.Console;

public class ThoughtPrinter implements ChatMessageObserver {

    private final Console console;

    public ThoughtPrinter(Console console) {
        this.console = console;
    }

    @Override
    public void update(ChatMessage message) {
        if (!(message instanceof AiMessage)) {
            return;
        }

        AiMessage msg = (AiMessage) message;
        String thoughts = msg.thinking();

        console.printThoughts(thoughts);
    }

}
