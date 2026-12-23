package com.nightsky.jagent.assistant;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;

import com.nightsky.jagent.support.CommandExecutor;
import com.nightsky.jagent.tools.DirectoryTools;
import com.nightsky.jagent.tools.FileTools;
import com.nightsky.jagent.tools.StringTools;
import com.nightsky.jagent.tools.SystemTools;
import com.nightsky.jagent.tools.ToolProviderSupplierFactory;
import com.nightsky.jagent.tools.WebTools;

import java.util.function.Supplier;

public class StreamingAssistantFactory implements Supplier<StreamingAssistant> {

    private static final Object[] HIGH_LEVEL_TOOLS = new Object[] {
        new DirectoryTools(),
        new FileTools(),
        new StringTools(),
        new SystemTools(),
        new WebTools()
    };

    private StreamingChatModel chatModel;
    private ChatMemory chatMemory;
    private CommandExecutor commandExecutor;

    public StreamingAssistantFactory(StreamingChatModel chatModel, ChatMemory chatMemory, CommandExecutor commandExecutor) {
        this.chatModel = chatModel;
        this.chatMemory = chatMemory;
        this.commandExecutor = commandExecutor;
    }

    @Override
    public StreamingAssistant get() {
        // TODO: maybe create a tool search strategy that take the user's query and matches it to a set of tools using the LLM
        var toolProviderSupplierFactory = new ToolProviderSupplierFactory(commandExecutor);
        var assistant = AiServices.builder(StreamingAssistant.class)
            .streamingChatModel(chatModel)
            .chatMemory(chatMemory)
            .tools(HIGH_LEVEL_TOOLS)
            .toolProvider(toolProviderSupplierFactory.get())
            .build();

        return assistant;
    }

}
