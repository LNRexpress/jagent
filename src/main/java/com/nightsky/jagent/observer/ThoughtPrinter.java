package com.nightsky.jagent.observer;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;

import com.nightsky.jagent.io.OutputRenderer;

public class ThoughtPrinter implements ChatMessageObserver, ChatModelListener {

    private final OutputRenderer renderer;

    public ThoughtPrinter(OutputRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void update(ChatMessage message) {
        if (!(message instanceof AiMessage)) {
            return;
        }

        AiMessage msg = (AiMessage) message;
        String thoughts = msg.thinking();

        renderer.renderThoughts(thoughts);
    }

    @Override
    public void onResponse(ChatModelResponseContext responseContext) {
        var chatResponse = responseContext.chatResponse();
        if (chatResponse == null) return;

        var aiMessage = responseContext.chatResponse().aiMessage();
        if (aiMessage == null) return;

        update(aiMessage);
    }

}
