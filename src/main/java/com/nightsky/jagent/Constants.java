package com.nightsky.jagent;

public class Constants {

    public static final String APP_NAME = "jagent";

    public static final String INFERENCE_PROVIDER_PROP_NAME = "inference.provider";
    public static final String INFERENCE_PROVIDER_ENDPOINT_PROP_NAME = "inference.provider.endpoint";
    public static final String MODEL_NAME_PROP_NAME = "model.name";
    public static final String INFERENCE_PROVIDER_ID_LLAMA_CPP = "llama.cpp";
    public static final String DEFAULT_API_BASE_ENDPOINT = "http://localhost:8080";
    public static final String MODEL_CONTEXT_SIZE_PROP_NAME = "model.context.size";
    public static final String DEFAULT_MODEL_CONTEXT_SIZE = "2048";

    public static final long COMMAND_TIMEOUT_MILLIS = 3 * 1000L; // 3 seconds

}
