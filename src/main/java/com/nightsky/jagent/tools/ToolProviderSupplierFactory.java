package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.ToolSpecifications;
import dev.langchain4j.service.tool.AiServiceTool;
import dev.langchain4j.service.tool.DefaultToolExecutor;
import dev.langchain4j.service.tool.ToolProvider;
import dev.langchain4j.service.tool.ToolProviderResult;

import com.nightsky.jagent.support.CommandExecutor;

import java.util.Locale;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ToolProviderSupplierFactory implements Supplier<ToolProvider> {

    private static final String OS = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);

    private Logger log;

    private final CommandExecutor executor;

    public ToolProviderSupplierFactory(CommandExecutor executor) {
        this.log = LoggerFactory.getLogger(getClass());
        this.executor = executor;
    }

    @Override
    public ToolProvider get() {
        return (toolProviderRequest) -> {
            var toolProviderResultBuilder = ToolProviderResult.builder();
            buildGrepTool(toolProviderResultBuilder);
            buildFindTool(toolProviderResultBuilder);
            return toolProviderResultBuilder.build();
        };
    }

    protected void buildGrepTool(ToolProviderResult.Builder builder) {
        if (!isMac() && !isUnix()) {
            return;
        }

        try {
            var grepTool = new GrepTool(executor);
            var grepMethod = GrepTool.class.getMethod("grep", int.class, String[].class);
            var grepToolSpec = ToolSpecifications.toolSpecificationFrom(grepMethod);
            var grepToolExecutor = new DefaultToolExecutor(grepTool, grepMethod);
            var aiServiceTool = AiServiceTool.builder()
                .toolSpecification(grepToolSpec)
                .toolExecutor(grepToolExecutor)
                .build();
            builder.add(aiServiceTool);
        } catch (Exception e) {
            log.error("Failed to build AI service tool for 'grep'", e);
        }
    }

    protected void buildFindTool(ToolProviderResult.Builder builder) {
        if (!isMac() && !isUnix()) {
            return;
        }

        try {
            var findTool = new FindTool(executor);
            var findMethod = FindTool.class.getMethod("find", String[].class);
            var findToolSpec = ToolSpecifications.toolSpecificationFrom(findMethod);
            var findToolExecutor = new DefaultToolExecutor(findTool, findMethod);
            var aiServiceTool = AiServiceTool.builder()
                .toolSpecification(findToolSpec)
                .toolExecutor(findToolExecutor)
                .build();
            builder.add(aiServiceTool);
        } catch (Exception e) {
            log.error("Failed to build AI service tool for 'find'", e);
        }
    }

    private boolean isMac() {
        return OS.contains("mac");
    }

    private boolean isUnix() {
        return OS.contains("nix") || OS.contains("nux") || OS.contains("aix");
    }

}
