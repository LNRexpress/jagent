package com.nightsky.jagent.memory;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageType;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;

import com.nightsky.jagent.observer.ChatMessageObserver;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.nightsky.jagent.Constants.*;
import static java.util.Objects.requireNonNullElse;

public class LiteRTLMChatMemory implements ChatMemory, ChatModelListener {

    private final Logger log;

    private String memoryId;

    private List<ModelChatMessage> chatMessages;

    private final List<ChatMessageObserver> chatMessageObservers;

    private int memoryTokenCount;

    private int maximumTokenCount;

    /**
     * Chat memory designed specifically for LiteRT-LM
     */
    public LiteRTLMChatMemory() {
        this.memoryId = UUID.randomUUID().toString();
        this.chatMessages = new LinkedList<>();
        this.chatMessageObservers = new ArrayList<>();

        this.memoryTokenCount = 0;
        this.maximumTokenCount = Integer.parseInt(
            requireNonNullElse(
                System.getProperty(MODEL_CONTEXT_SIZE_PROP_NAME),
                DEFAULT_MODEL_CONTEXT_SIZE
            )
        );

        this.log = LoggerFactory.getLogger(getClass());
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
        memoryTokenCount = 0;
    }

    @Override
    public void onResponse(ChatModelResponseContext responseContext) {
        var chatResponse = responseContext.chatResponse();
        if (chatResponse == null) return;

        var tokenUsage = chatResponse.tokenUsage();
        if (tokenUsage == null) return;

        memoryTokenCount = tokenUsage.totalTokenCount();

        double tokenCountThreshold = 0.9 * ((double) maximumTokenCount);

        if (((double)memoryTokenCount) > tokenCountThreshold) {
            log.warn("Memory is too large. Compaction needed.");
        }
    }

    public void addChatMessageObserver(ChatMessageObserver observer) {
        chatMessageObservers.add(observer);
    }

    public void notifyChatMessageObservers(ChatMessage message) {
        chatMessageObservers.forEach(observer -> observer.update(message));
    }

}
