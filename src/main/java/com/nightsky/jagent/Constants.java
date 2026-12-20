package com.nightsky.jagent;

public class Constants {

    public static final String APP_NAME = "jagent";

    // Defaults
    public static final String DEFAULT_API_BASE_ENDPOINT = "http://localhost:8080";
    public static final String DEFAULT_MODEL_CONTEXT_SIZE = "2048";

    // Property names
    public static final String INFERENCE_PROVIDER_ENDPOINT_PROP_NAME = "inference.provider.endpoint";
    public static final String INFERENCE_PROVIDER_PROP_NAME = "inference.provider";
    public static final String MODEL_CONTEXT_SIZE_PROP_NAME = "model.context.size";
    public static final String MODEL_NAME_PROP_NAME = "model.name";

    // Inference provider IDs
    public static final String INFERENCE_PROVIDER_ID_LITERT_LM = "litert-lm";
    public static final String INFERENCE_PROVIDER_ID_LLAMA_CPP = "llama.cpp";

    // Memory compaction
    public static final String COMPACTED_CONVERSATION_USER_MESSAGE =
        "The following message is a summary of our prior interactions. " +
        "Use the summary to inform your forthcoming actions.";

    public static final long COMMAND_TIMEOUT_MILLIS = 3 * 1000L; // 3 seconds

}
