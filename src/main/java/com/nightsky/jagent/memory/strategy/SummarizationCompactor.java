package com.nightsky.jagent.memory.strategy;

import com.nightsky.jagent.model.ChatModelFactory;
import com.nightsky.jagent.subagent.MemoryCompactor;
import dev.langchain4j.service.AiServices;

public class SummarizationCompactor implements MemoryCompactionStrategy {

    @Override
    public String compact(String conversationText) {
        var chatModelFactory = new ChatModelFactory(java.util.List.of());
        var memoryCompactingSubagent = AiServices.builder(MemoryCompactor.class)
            .chatModel(chatModelFactory.get())
            .build();
        return memoryCompactingSubagent.compact(conversationText);
    }
}
