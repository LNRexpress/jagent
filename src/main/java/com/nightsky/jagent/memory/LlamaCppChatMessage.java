package com.nightsky.jagent.memory;

import dev.langchain4j.data.message.ChatMessage;

public record LlamaCppChatMessage(ChatMessage chatMessage, int tokenCount) {}
