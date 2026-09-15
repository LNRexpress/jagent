package com.nightsky.jagent.observer;

import dev.langchain4j.data.message.ChatMessage;

public interface ChatMessageObserver {

    public void update(ChatMessage message);

}
