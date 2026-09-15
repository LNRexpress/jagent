package com.nightsky.jagent.model;

import dev.langchain4j.model.chat.ChatModel;

import java.util.function.Supplier;

public interface ChatModelSupplier extends Supplier<ChatModel> {

    public ChatModel get();

}
