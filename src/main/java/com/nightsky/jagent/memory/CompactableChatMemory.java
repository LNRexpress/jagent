package com.nightsky.jagent.memory;

import dev.langchain4j.memory.ChatMemory;

public interface CompactableChatMemory extends ChatMemory {

    public void compact();

}
