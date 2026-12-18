package com.nightsky.jagent.model;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

import static com.nightsky.jagent.Constants.*;
import static java.util.Objects.requireNonNullElse;

public class ChatModelFactory extends ModelFactory implements Supplier<ChatModel> {

    private final List<ChatModelListener> chatModelListeners;

    public ChatModelFactory(List<ChatModelListener> chatModelListeners) {
        this.chatModelListeners = chatModelListeners;
    }

    @Override
    public ChatModel get() {
        String apiBaseEndpoint = requireNonNullElse(
            System.getProperty(INFERENCE_PROVIDER_ENDPOINT_PROP_NAME),
            DEFAULT_API_BASE_ENDPOINT
        );

        String modelName = requireNonNullElse(
            System.getProperty(MODEL_NAME_PROP_NAME),
            "local-model"
        );

        var builder = OpenAiChatModel.builder()
            .baseUrl(apiBaseEndpoint + "/v1")
            .apiKey("local-provider-does-not-require-key") // Dummy token value
            .modelName(modelName)
            .listeners(chatModelListeners)
            .returnThinking(true)
            .timeout(Duration.ofSeconds(3600))
            .logRequests(isRequestLoggingEnabled())
            .logResponses(isResponseLoggingEnabled());

        return builder.build();
    }

}
