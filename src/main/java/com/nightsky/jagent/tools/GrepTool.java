package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.SearchBehavior;
import dev.langchain4j.agent.tool.Tool;

import com.nightsky.jagent.support.CommandExecutor;

import org.apache.commons.exec.CommandLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GrepTool {

    private Logger log;

    private final CommandExecutor executor;

    public GrepTool(CommandExecutor executor) {
        this.log = LoggerFactory.getLogger(getClass());
        this.executor = executor;
    }

    @Tool(
        value = "Executes the `grep` command",
        searchBehavior = SearchBehavior.ALWAYS_VISIBLE
    )
    public String grep(
        @P(name = "expectedReturnCode",
           description = "The expected return code of the `grep` command.",
           required = true,
           defaultValue = "0") int expectedReturnCode,
        @P(name = "arguments",
           description = "The arguments to supply to the `grep` command. This parameter is an array, and each `grep` argument shall be its own element in this parameter array.",
           required = true) String ... arguments
    ) {
        var cmdLine = new CommandLine("grep");

        for (String arg : arguments) {
            cmdLine.addArgument(arg);
        }

        log.debug("Executing grep: {}", cmdLine);

        return executor.execute(cmdLine, expectedReturnCode, "[ERROR] Failed to execute grep. Perhaps try another form.");
    }

}
