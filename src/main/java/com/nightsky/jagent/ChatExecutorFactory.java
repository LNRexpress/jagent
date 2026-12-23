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
import static java.util.Objects.requireNonNull;

public class ChatExecutorFactory {

    private final ChatMemory chatMemory;

    public ChatExecutorFactory(ChatMemory chatMemory) {
        this.chatMemory = requireNonNull(chatMemory);
    }

    public ChatExecutor createBlocking(ChatModel chatModel) {
        var commandExecutor = new CommandExecutor(COMMAND_TIMEOUT_MILLIS);
        var assistant = new AssistantFactory(requireNonNull(chatModel), chatMemory, commandExecutor).get();
        return new BlockingChatExecutor(assistant);
    }

    public ChatExecutor createStreaming(StreamingChatModel streamingChatModel) {
        var commandExecutor = new CommandExecutor(COMMAND_TIMEOUT_MILLIS);
        var assistant = new StreamingAssistantFactory(requireNonNull(streamingChatModel), chatMemory, commandExecutor).get();
        return new StreamingChatExecutor(assistant);
    }

}
