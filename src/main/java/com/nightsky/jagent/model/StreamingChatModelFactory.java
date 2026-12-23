package com.nightsky.jagent.model;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

import static com.nightsky.jagent.Constants.*;
import static java.util.Objects.requireNonNullElse;

public class StreamingChatModelFactory extends ModelFactory implements Supplier<StreamingChatModel> {

    private final List<ChatModelListener> chatModelListeners;

    public StreamingChatModelFactory(List<ChatModelListener> chatModelListeners) {
        this.chatModelListeners = chatModelListeners;
    }

    @Override
    public StreamingChatModel get() {
        String apiBaseEndpoint = requireNonNullElse(
            System.getProperty(INFERENCE_PROVIDER_ENDPOINT_PROP_NAME),
            DEFAULT_API_BASE_ENDPOINT
        );

        String modelName = requireNonNullElse(
            System.getProperty(MODEL_NAME_PROP_NAME),
            "local-model"
        );

        var builder = OpenAiStreamingChatModel.builder()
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
