package com.nightsky.jagent.exception;

public class UnsupportedInferenceProviderException extends UnsupportedOperationException {

    public UnsupportedInferenceProviderException(String inferenceProviderId) {
        super("Unsupported inference provider: '%s'".formatted(inferenceProviderId));
    }

}
