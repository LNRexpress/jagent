package com.nightsky.jagent.assistant;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;

import com.nightsky.jagent.tools.DirectoryTools;
import com.nightsky.jagent.tools.FileTools;
import com.nightsky.jagent.tools.StringTools;
import com.nightsky.jagent.tools.SystemTools;
import com.nightsky.jagent.tools.ToolProviderSupplierFactory;
import com.nightsky.jagent.tools.WebTools;

import java.util.function.Supplier;

public class AssistantFactory implements Supplier<Assistant> {

    private static final Object[] HIGH_LEVEL_TOOLS = new Object[] {
        new DirectoryTools(),
        new FileTools(),
        new StringTools(),
        new SystemTools(),
        new WebTools()
    };

    private ChatModel chatModel;
    private ChatMemory chatMemory;

    public AssistantFactory(ChatModel chatModel, ChatMemory chatMemory) {
        this.chatModel = chatModel;
        this.chatMemory = chatMemory;
    }

    @Override
    public Assistant get() {
        // TODO: maybe create a tool search strategy that take the user's query and matches it to a set of tools using the LLM
        var toolProviderSupplierFactory = new ToolProviderSupplierFactory();
        var assistant = AiServices.builder(Assistant.class)
            .chatModel(chatModel)
            .chatMemory(chatMemory)
            .tools(HIGH_LEVEL_TOOLS)
            .toolProvider(toolProviderSupplierFactory.get())
            .build();

        return assistant;
    }

}
