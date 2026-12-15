package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.ToolSpecifications;
import dev.langchain4j.service.tool.AiServiceTool;
import dev.langchain4j.service.tool.DefaultToolExecutor;
import dev.langchain4j.service.tool.ToolProvider;
import dev.langchain4j.service.tool.ToolProviderResult;

import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.nightsky.jagent.support.SystemSupport.isMac;
import static com.nightsky.jagent.support.SystemSupport.isUnix;

public class ToolProviderSupplierFactory implements Supplier<ToolProvider> {

    private Logger log;

    public ToolProviderSupplierFactory() {
        this.log = LoggerFactory.getLogger(getClass());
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
            var grepTool = new GrepTool();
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
            var findTool = new FindTool();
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

}
