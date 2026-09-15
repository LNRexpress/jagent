package com.nightsky.jagent.memory;

import dev.langchain4j.memory.ChatMemory;

import java.util.function.Supplier;

public interface ChatMemorySupplier extends Supplier<ChatMemory> {

    public ChatMemory get();

}
