package com.nightsky.jagent.subagent;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface MemoryCompactor {

    @SystemMessage(fromResource = "memory-compactor-system-message.txt")
    @UserMessage(fromResource = "memory-compactor-user-message.txt")
    @Agent(name = "memory-compactor", description = "Compacts the conversation history between the user and the model/assistant")
    String compact(@V("conversation") String conversation);

}
