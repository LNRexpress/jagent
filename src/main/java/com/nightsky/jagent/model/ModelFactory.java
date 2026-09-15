package com.nightsky.jagent.model;

import static java.util.Objects.requireNonNullElse;

public class ModelFactory {

    protected boolean isRequestLoggingEnabled() {
        String propertyValue = requireNonNullElse(
            System.getProperty("log.model.requests"),
            "false"
        );

        return Boolean.valueOf(propertyValue);
    }

    protected boolean isResponseLoggingEnabled() {
        String propertyValue = requireNonNullElse(
            System.getProperty("log.model.responses"),
            "false"
        );

        return Boolean.valueOf(propertyValue);
    }

}
