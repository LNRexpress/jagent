package com.nightsky.jagent;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;

import com.nightsky.jagent.assistant.AssistantFactory;
import com.nightsky.jagent.assistant.StreamingAssistantFactory;
import com.nightsky.jagent.execution.BlockingChatExecutor;
import com.nightsky.jagent.execution.ChatExecutor;
import com.nightsky.jagent.execution.StreamingChatExecutor;
import com.nightsky.jagent.support.CommandExecutor;

import static com.nightsky.jagent.Constants.COMMAND_TIMEOUT_MILLIS;

public class ChatExecutorFactory {

    private final ChatModel chatModel;
    private final StreamingChatModel streamingChatModel;
    private final ChatMemory chatMemory;

    public ChatExecutorFactory(ChatModel chatModel, StreamingChatModel streamingChatModel, ChatMemory chatMemory) {
        this.chatModel = chatModel;
        this.streamingChatModel = streamingChatModel;
        this.chatMemory = chatMemory;
    }

    public ChatExecutor create(boolean streaming) {
        var commandExecutor = new CommandExecutor(COMMAND_TIMEOUT_MILLIS);

        if (streaming) {
            var streamingAssistantFactory = new StreamingAssistantFactory(streamingChatModel, chatMemory, commandExecutor);
            var streamingAssistant = streamingAssistantFactory.get();
            return new StreamingChatExecutor(streamingAssistant);
        }

        var assistantFactory = new AssistantFactory(chatModel, chatMemory, commandExecutor);
        var assistant = assistantFactory.get();

        return new BlockingChatExecutor(assistant);
    }

}
