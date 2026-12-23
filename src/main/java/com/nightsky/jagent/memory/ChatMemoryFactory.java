package com.nightsky.jagent.memory;

import dev.langchain4j.memory.ChatMemory;

import com.nightsky.jagent.exception.UnsupportedInferenceProviderException;

import java.util.function.Supplier;

import org.apache.commons.lang3.Strings;

import static com.nightsky.jagent.Constants.INFERENCE_PROVIDER_ID_LITERT_LM;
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
            return new LlamaCppChatMemory();
        }

        if (Strings.CI.equals(INFERENCE_PROVIDER_ID_LITERT_LM, inferenceProviderId)) {
            return new LiteRTLMChatMemory();
        }

        // Currently, only LiteRT-LM and llama.cpp are supported
        throw new UnsupportedInferenceProviderException(inferenceProviderId);
    }

}
