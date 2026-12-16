package com.nightsky.jagent.memory;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageType;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.service.AiServices;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nightsky.jagent.model.ChatModelFactory;
import com.nightsky.jagent.observer.ChatMessageObserver;
import com.nightsky.jagent.subagent.MemoryCompactor;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.nightsky.jagent.Constants.*;
import static java.util.Objects.requireNonNullElse;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class LlamaCppChatMemory implements CompactableChatMemory {

    private static final String TOKENIZE_CONTENT_TYPE = "application/json";
    private static final String TOKENIZE_ENDPOINT = "/tokenize";
    private static final String TOKENIZE_CONTENT_FIELD = "content";

    private static final String CONTENT_TYPE_HEADER = "Content-Type";

    private static final String COMPACTED_CONVERSATION_USER_MESSAGE = """
        The follow message is a summary of our prior interactions. Use the summary to inform your forthcoming actions.
    """.trim();

    private final Logger log;

    private final ObjectMapper mapper = new ObjectMapper();

    private String apiBaseEndpoint;

    private String memoryId;

    private List<LlamaCppChatMessage> chatMessages;

    private int maximumContextSize;

    private final List<ChatMessageObserver> chatMessageObservers;

    /**
     * Chat memory designed specifically for llama.cpp
     */
    public LlamaCppChatMemory() {
        this.apiBaseEndpoint = requireNonNullElse(
            System.getProperty(INFERENCE_PROVIDER_ENDPOINT_PROP_NAME),
            DEFAULT_API_BASE_ENDPOINT
        );
        this.memoryId = UUID.randomUUID().toString();
        this.chatMessages = new LinkedList<>();
        this.maximumContextSize = Integer.parseInt(
            requireNonNullElse(
                System.getProperty(MODEL_CONTEXT_SIZE_PROP_NAME),
                DEFAULT_MODEL_CONTEXT_SIZE
            )
        );
        this.log = LoggerFactory.getLogger(getClass());
        this.chatMessageObservers = new ArrayList<>();
    }

    @Override
    public Object id() {
        return this.memoryId;
    }

    @Override
    public void add(ChatMessage message) {
        Optional<LlamaCppChatMessage> opSystemMessage = chatMessages.stream()
            .filter(msg -> msg.chatMessage() instanceof SystemMessage)
            .findFirst();
        if (message instanceof SystemMessage && opSystemMessage.isPresent()) {
            // Do not add a second system message
            return;
        }

        int tokenCount = getTokenCountForMessage(message);

        notifyChatMessageObservers(message);

        log.debug("Context size (pre-compaction): {}", getConversationTokenCount());

        // add() is called before messages(); so, we can compact the memory, if needed,
        // before adding the ChatMessage to the internal List.
        compactConversationIfNeeded(message);

        // TODO: check if the compacted conversation + the new message fit in the context window

        chatMessages.add(new LlamaCppChatMessage(message, tokenCount));
    }

    @Override
    public List<ChatMessage> messages() {
        return chatMessages.stream().map(m -> m.chatMessage()).toList();
    }

    @Override
    public void clear() {
        // Remove all messages execept the first system message:
        List<LlamaCppChatMessage> retainedMessages = chatMessages.stream()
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

    /**
     * Compacts the conversation, if needed. Compaction is "needed" when the
     * conversation reaches 90% of the model's context window size.
     *
     * @param message The message that is being added to the conversation / memory
     */
    protected void compactConversationIfNeeded(ChatMessage message) {
        int tokenCount = getTokenCountForMessage(message);
        double contextSizeThreshold = 0.9 * ((double) maximumContextSize);
        double futureContextSize = ((double) tokenCount) + ((double) getConversationTokenCount());
        if (futureContextSize > contextSizeThreshold) {
            compact();
            log.debug("Context size (post-compaction): {}", getConversationTokenCount());
        }
    }

    protected String getChatMessageText(ChatMessage message) {
        // DRAGONS: The UserMessage and ToolExecutionResultMessage cases will throw an exception in complex cases
        // TODO: Figure out how to best handle exceptions thrown from UserMessage or ToolExecutionResultMessage
        var text = switch (message) {
            case SystemMessage m -> m.text();
            case UserMessage m -> m.singleText();
            case AiMessage m -> isNotBlank(m.text()) ? m.text() : "";
            case ToolExecutionResultMessage m -> m.toString();
            default -> "";
        };

        return text;
    }

    /**
     * Calculates an approximate token count for the given chat message.
     *
     * @param message The chat message for which a token count should be determined
     * @return The number of tokens in the chat message
     */
    protected int getTokenCountForMessage(ChatMessage message) {
        var text = getChatMessageText(message);
        return getTokenCountForText(text);
    }

    /**
     * Builds the JSON request body for the /tokenize endpoint.
     *
     * <p>Jackson performs the escaping. This avoids the broken-JSON bug class that
     * comes from building JSON with string formatting.
     *
     * @param text The text to send to the tokenization endpoint
     * @return The request body, as a JSON string
     * @throws JsonProcessingException If the text cannot be serialized to JSON
     */
    private String buildTokenizePayload(String text) throws JsonProcessingException {
        return mapper.writeValueAsString(Map.of(TOKENIZE_CONTENT_FIELD, text));
    }

    /**
     * Obtains the number of tokens associated with a single piece of text.
     *
     * @param text The text for which the token count should be obtained.
     * @return The number of tokens
     */
    protected int getTokenCountForText(String text) {
        try (var client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build()
        ) {
            var jsonPayload = buildTokenizePayload(text);

            var request = HttpRequest.newBuilder()
                .uri(URI.create(apiBaseEndpoint + TOKENIZE_ENDPOINT))
                .header(CONTENT_TYPE_HEADER, TOKENIZE_CONTENT_TYPE)
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            Map<String, ArrayList<Integer>> body = mapper.readValue(
                response.body(),
                new TypeReference<Map<String, ArrayList<Integer>>>() {}
            );
            return body.get("tokens").size();
        } catch (Exception e) {
            log.error("Failed to obtain token count for: %s".formatted(text), e);
            return 0;
        }
    }

    /**
     * Determines the current size (in tokens) of the conversation (the chat messages in memory).
     *
     * @return The number of tokens in the conversation.
     */
    protected int getConversationTokenCount() {
        return chatMessages.stream().mapToInt(m -> m.tokenCount()).sum();
    }

    /**
     * Compacts the agent's memory so that it can fit within the model's context.
     */
    @Override
    public void compact() {
        var chatModelFactory = new ChatModelFactory();
        var memoryCompactingSubagent = AiServices.builder(MemoryCompactor.class)
            .chatModel(chatModelFactory.get())
            .build();
        var conversation = packConversation();
        var compactedConversation = memoryCompactingSubagent.compact(conversation);

        // Remove all messages execept the first system message
        clear();

        // Add a user message to the list introducing the compacted conversation
        chatMessages.add(new LlamaCppChatMessage(
            UserMessage.from(COMPACTED_CONVERSATION_USER_MESSAGE),
            getTokenCountForText(COMPACTED_CONVERSATION_USER_MESSAGE)
        ));

        // Add the compacted conversation to the list
        chatMessages.add(new LlamaCppChatMessage(
            UserMessage.from(compactedConversation),
            getTokenCountForText(compactedConversation)
        ));
    }

    protected String packConversation() {
        return chatMessages.stream()
            .map(this::unwrapChatMessage)
            .filter(StringUtils::isNotBlank)
            .collect(Collectors.joining("\n\n"));
    }

    protected String unwrapChatMessage(LlamaCppChatMessage message) {
        var buf = new StringBuilder("");

        switch(message.chatMessage().type()) {
            case SYSTEM:
                var systemMessage = (SystemMessage) message.chatMessage();
                buf.append("--------\n");
                buf.append("SYSTEM: %s%n".formatted(systemMessage.text()));
                break;
            case USER:
                var userMessage = (UserMessage) message.chatMessage();
                buf.append("--------\n");
                buf.append("USER: %s%n".formatted(userMessage.singleText()));
                break;
            case AI:
                var aiMessage = (AiMessage) message.chatMessage();
                if (isNotBlank(aiMessage.text())) {
                    buf.append("--------\n");
                    buf.append("ASSISTANT: %s%n".formatted(aiMessage.text()));
                } else if (aiMessage.hasToolExecutionRequests()) {
                    aiMessage.toolExecutionRequests().stream().forEach(request -> {
                        buf.append("--------\n");
                        buf.append("TOOL EXECUTION ID: %s%n".formatted(request.id()));
                        buf.append("TOOL NAME: %s%n".formatted(request.name()));
                        buf.append("TOOL ARGUMENTS: %n%s%n".formatted(request.arguments()));
                    });
                }
                break;
            case TOOL_EXECUTION_RESULT:
                var toolExecutionResultMessage = (ToolExecutionResultMessage) message.chatMessage();
                buf.append("--------\n");
                buf.append("TOOL EXECUTION ID: %s%n".formatted(toolExecutionResultMessage.id()));
                buf.append("TOOL NAME: %s%n".formatted(toolExecutionResultMessage.toolName()));
                buf.append("TOOL RESULT: %n%s%n".formatted(toolExecutionResultMessage.text()));
                break;
            default:
                break;
        }

        return buf.toString();
    }

}
