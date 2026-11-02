package com.nightsky.jagent.assistant;

import dev.langchain4j.service.SystemMessage;

public interface Assistant {

    @SystemMessage(fromResource = "assistant-system-message.txt")
    public String prompt(String userMessage);

}
