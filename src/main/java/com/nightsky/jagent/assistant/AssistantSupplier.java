package com.nightsky.jagent.assistant;

import java.util.function.Supplier;

public interface AssistantSupplier extends Supplier<Assistant> {

    public Assistant get();

}
