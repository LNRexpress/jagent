package com.nightsky.jagent.tools;

import dev.langchain4j.service.tool.ToolProvider;

import java.util.function.Supplier;

public interface ToolProviderSupplier extends Supplier<ToolProvider> {

    public ToolProvider get();

}
