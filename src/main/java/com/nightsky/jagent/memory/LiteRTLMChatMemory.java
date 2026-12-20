package com.nightsky.jagent.memory;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageType;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;

import com.nightsky.jagent.memory.strategy.ConversationPacker;
import com.nightsky.jagent.memory.strategy.DefaultConversationPacker;
import com.nightsky.jagent.memory.strategy.MemoryCompactionStrategy;
import com.nightsky.jagent.memory.strategy.SummarizationCompactor;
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

public class LiteRTLMChatMemory implements ChatModelListener, CompactableChatMemory {

    private final Logger log;

    private String memoryId;

    private List<ModelChatMessage> chatMessages;

    private final List<ChatMessageObserver> chatMessageObservers;

    private int memoryTokenCount;

    private int maximumTokenCount;

    private final ConversationPacker packer;

    private final MemoryCompactionStrategy strategy;

    private static final String COMPACTED_CONVERSATION_USER_MESSAGE = """
        The follow message is a summary of our prior interactions. Use the summary to inform your forthcoming actions.
    """.trim();

    /**
     * Chat memory designed specifically for LiteRT-LM
     */
    public LiteRTLMChatMemory() {
        this(new DefaultConversationPacker(), new SummarizationCompactor());
    }

    public LiteRTLMChatMemory(ConversationPacker packer, MemoryCompactionStrategy strategy) {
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
        this.packer = packer;
        this.strategy = strategy;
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

        compactConversationIfNeeded(message);

        chatMessages.add(new ModelChatMessage(message, 0));
    }

    @Override
    public List<ChatMessage> messages() {
        return chatMessages.stream().map(m -> m.chatMessage()).toList();
    }

    @Override
    public void clear() {
        // Remove all messages except the first system message:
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

    @Override
    public void compact() {
        String packed = packer.pack(chatMessages);
        String compacted = strategy.compact(packed);

        // Remove all messages execept the first system message
        List<ModelChatMessage> retainedMessages = chatMessages.stream()
            .filter(m -> m.chatMessage().type() == ChatMessageType.SYSTEM)
            .limit(1)
            .toList();

        chatMessages.clear();
        chatMessages.addAll(retainedMessages);

        // Add a user message to the list introducing the compacted conversation
        chatMessages.add(new ModelChatMessage(
            UserMessage.from(COMPACTED_CONVERSATION_USER_MESSAGE),
            0
        ));

        // Add the compacted conversation to the list
        chatMessages.add(new ModelChatMessage(
            UserMessage.from(compacted),
            0
        ));

        memoryTokenCount = 0;

        log.debug("Memory compacted.");
    }

    protected void compactConversationIfNeeded(ChatMessage message) {
        double threshold = 0.9 * ((double) maximumTokenCount);
        if (((double) memoryTokenCount) > threshold) {
            compact();
        }
    }

    public void addChatMessageObserver(ChatMessageObserver observer) {
        chatMessageObservers.add(observer);
    }

    public void notifyChatMessageObservers(ChatMessage message) {
        chatMessageObservers.forEach(observer -> observer.update(message));
    }

}
