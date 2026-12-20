package com.nightsky.jagent.memory.strategy;

import com.nightsky.jagent.memory.ModelChatMessage;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;

import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class DefaultConversationPacker implements ConversationPacker {

    @Override
    public String pack(List<ModelChatMessage> messages) {
        StringBuilder buf = new StringBuilder();
        for (ModelChatMessage message : messages) {
            String unpacked = unwrapChatMessage(message);
            if (StringUtils.isNotBlank(unpacked)) {
                buf.append(unpacked).append("\n\n");
            }
        }
        return buf.toString().trim();
    }

    private String unwrapChatMessage(ModelChatMessage message) {
        StringBuilder buf = new StringBuilder("");
        ChatMessage chatMessage = message.chatMessage();

        switch (chatMessage.type()) {
            case SYSTEM:
                SystemMessage systemMessage = (SystemMessage) chatMessage;
                buf.append("--------\n");
                buf.append("SYSTEM: %s%n".formatted(systemMessage.text()));
                break;
            case USER:
                UserMessage userMessage = (UserMessage) chatMessage;
                buf.append("--------\n");
                buf.append("USER: %s%n".formatted(userMessage.singleText()));
                break;
            case AI:
                AiMessage aiMessage = (AiMessage) chatMessage;
                if (StringUtils.isNotBlank(aiMessage.text())) {
                    buf.append("--------\n");
                    buf.append("ASSISTANT: %s%n".formatted(aiMessage.text()));
                }
                if (aiMessage.hasToolExecutionRequests()) {
                    aiMessage.toolExecutionRequests().stream().forEach(request -> {
                        buf.append("--------\n");
                        buf.append("TOOL EXECUTION ID: %s%n".formatted(request.id()));
                        buf.append("TOOL NAME: %s%n".formatted(request.name()));
                        buf.append("TOOL ARGUMENTS: %n%s%n".formatted(request.arguments()));
                    });
                }
                break;
            case TOOL_EXECUTION_RESULT:
                ToolExecutionResultMessage toolExecutionResultMessage = (ToolExecutionResultMessage) chatMessage;
                buf.append("--------\n");
                buf.append("TOOL EXECUTION ID: %s%n".formatted(toolExecutionResultMessage.id()));
                buf.append("TOOL NAME: %s%n".formatted(toolExecutionResultMessage.toolName()));
                buf.append("TOOL RESULT: %n%s%n".formatted(toolExecutionResultMessage.text()));
                break;
            default:
                break;
        }
        return buf.toString();
    }
}
