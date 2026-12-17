package com.nightsky.jagent.memory;

import dev.langchain4j.data.message.ChatMessage;

public record ModelChatMessage(ChatMessage chatMessage, int tokenCount) {}
