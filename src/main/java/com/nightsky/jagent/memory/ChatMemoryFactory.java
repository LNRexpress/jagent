package com.nightsky.jagent.memory;

import dev.langchain4j.memory.ChatMemory;

import com.nightsky.jagent.exception.UnsupportedInferenceProviderException;
import com.nightsky.jagent.observer.ThoughtPrinter;

import java.util.function.Supplier;

import org.apache.commons.lang3.Strings;

import static com.nightsky.jagent.Constants.INFERENCE_PROVIDER_ID_LLAMA_CPP;
import static com.nightsky.jagent.Constants.INFERENCE_PROVIDER_PROP_NAME;
import static java.util.Objects.requireNonNullElse;

public class ChatMemoryFactory implements Supplier<ChatMemory> {

    @Override
    public ChatMemory get() {
        String inferenceProviderId = requireNonNullElse(
            System.getProperty(INFERENCE_PROVIDER_PROP_NAME),
            INFERENCE_PROVIDER_ID_LLAMA_CPP
        );

        if (Strings.CI.equals(INFERENCE_PROVIDER_ID_LLAMA_CPP, inferenceProviderId)) {
            var memory = new LlamaCppChatMemory();
            memory.addChatMessageObserver(new ThoughtPrinter());
            return memory;
        }

        // Currently, only llama.cpp is supported
        throw new UnsupportedInferenceProviderException(inferenceProviderId);
    }

}
