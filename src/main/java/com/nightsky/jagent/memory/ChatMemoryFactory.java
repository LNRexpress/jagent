package com.nightsky.jagent.memory;

import dev.langchain4j.memory.ChatMemory;

import com.nightsky.jagent.exception.UnsupportedInferenceProviderException;
import com.nightsky.jagent.observer.ThoughtPrinter;
import com.nightsky.jagent.support.Console;

import java.util.function.Supplier;

import org.apache.commons.lang3.Strings;

import static com.nightsky.jagent.Constants.INFERENCE_PROVIDER_ID_LITERT_LM;
import static com.nightsky.jagent.Constants.INFERENCE_PROVIDER_ID_LLAMA_CPP;
import static com.nightsky.jagent.Constants.INFERENCE_PROVIDER_PROP_NAME;
import static java.util.Objects.requireNonNullElse;

public class ChatMemoryFactory implements Supplier<ChatMemory> {

    private final Console console;

    public ChatMemoryFactory(Console console) {
        this.console = console;
    }

    @Override
    public ChatMemory get() {
        String inferenceProviderId = requireNonNullElse(
            System.getProperty(INFERENCE_PROVIDER_PROP_NAME),
            INFERENCE_PROVIDER_ID_LLAMA_CPP
        );

        if (Strings.CI.equals(INFERENCE_PROVIDER_ID_LLAMA_CPP, inferenceProviderId)) {
            var memory = new LlamaCppChatMemory();
            memory.addChatMessageObserver(new ThoughtPrinter(console));
            return memory;
        }

        if (Strings.CI.equals(INFERENCE_PROVIDER_ID_LITERT_LM, inferenceProviderId)) {
            var memory = new LiteRTLMChatMemory();
            memory.addChatMessageObserver(new ThoughtPrinter(console));
            return memory;
        }

        // Currently, only LiteRT-LM and llama.cpp are supported
        throw new UnsupportedInferenceProviderException(inferenceProviderId);
    }

}
