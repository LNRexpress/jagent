package com.nightsky.jagent.assistant;

import dev.langchain4j.memory.ChatMemory;

public class AgentAssistant implements Assistant {

    private Assistant assistant;

    private ChatMemory chatMemory;

    public AgentAssistant(Assistant assistant, ChatMemory chatMemory) {
        this.assistant = assistant;
        this.chatMemory = chatMemory;
    }

    @Override
    public String prompt(String userMessage) {
        return this.assistant.prompt(userMessage);
    }

    public Assistant getAssistant() {
        return this.assistant;
    }

    public ChatMemory getChatMemory() {
        return this.chatMemory;
    }

}
