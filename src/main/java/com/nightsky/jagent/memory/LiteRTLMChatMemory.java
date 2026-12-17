package com.nightsky.jagent.memory;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageType;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.memory.ChatMemory;

import com.nightsky.jagent.observer.ChatMessageObserver;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class LiteRTLMChatMemory implements ChatMemory {

    private String memoryId;

    private List<ModelChatMessage> chatMessages;

    private final List<ChatMessageObserver> chatMessageObservers;

    /**
     * Chat memory designed specifically for LiteRT-LM
     */
    public LiteRTLMChatMemory() {
        this.memoryId = UUID.randomUUID().toString();
        this.chatMessages = new LinkedList<>();
        this.chatMessageObservers = new ArrayList<>();
    }

    @Override
    public Object id() {
        return this.memoryId;
    }

    @Override
    public void add(ChatMessage message) {
        Optional<ModelChatMessage> opSystemMessage = chatMessages.stream()
            .filter(msg -> msg.chatMessage() instanceof SystemMessage)
            .findFirst();
        if (message instanceof SystemMessage && opSystemMessage.isPresent()) {
            // Do not add a second system message
            return;
        }

        notifyChatMessageObservers(message);

        chatMessages.add(new ModelChatMessage(message, 0));
    }

    @Override
    public List<ChatMessage> messages() {
        return chatMessages.stream().map(m -> m.chatMessage()).toList();
    }

    @Override
    public void clear() {
        // Remove all messages execept the first system message:
        List<ModelChatMessage> retainedMessages = chatMessages.stream()
            .filter(m -> m.chatMessage().type() == ChatMessageType.SYSTEM)
            .limit(1)
            .toList();

        chatMessages.clear();
        chatMessages.addAll(retainedMessages);
    }

    public void addChatMessageObserver(ChatMessageObserver observer) {
        chatMessageObservers.add(observer);
    }

    public void notifyChatMessageObservers(ChatMessage message) {
        chatMessageObservers.forEach(observer -> observer.update(message));
    }

}
