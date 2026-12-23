package com.nightsky.jagent.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;

public interface StreamingAssistant {

    @SystemMessage(fromResource = "assistant-system-message.txt")
    TokenStream prompt(String userMessage);

}
