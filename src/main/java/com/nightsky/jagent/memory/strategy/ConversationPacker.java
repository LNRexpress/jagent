package com.nightsky.jagent.memory.strategy;

import com.nightsky.jagent.memory.ModelChatMessage;

import java.util.List;

public interface ConversationPacker {
    String pack(List<ModelChatMessage> messages);
}
