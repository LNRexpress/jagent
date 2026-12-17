package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.SearchBehavior;
import dev.langchain4j.agent.tool.Tool;

import com.nightsky.jagent.support.CommandExecutor;

import org.apache.commons.exec.CommandLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.commons.lang3.StringUtils.isBlank;

public class FindTool {

    private Logger log;

    private final CommandExecutor executor;

    public FindTool(CommandExecutor executor) {
        this.log = LoggerFactory.getLogger(getClass());
        this.executor = executor;
    }

    @Tool(
        value = "Executes the `find` command",
        searchBehavior = SearchBehavior.ALWAYS_VISIBLE
    )
    public String find(
        @P(name = "arguments",
           description = "The arguments to supply to the `find` command. This parameter is an array, and each `find` argument shall be its own element in this parameter array. Note that the '-exec', '-delete', and '-fprint' options are not permitted.",
           required = true) String ... arguments
    ) {
        var cmdLine = new CommandLine("find");

        for (String arg : arguments) {
            if (isForbiddenArgument(arg)) {
                return "[ERROR] The '%s' argument is not permitted.".formatted(arg);
            }
            cmdLine.addArgument(arg);
        }

        log.debug("Executing find: {}", cmdLine);

        return executor.execute(cmdLine, 0);
    }

    /**
     * Checks whether the given argument contains a forbidden option.
     * The forbidden options are: -exec, -delete, and -fprint.
     *
     * @param arg The argument to check
     * @return true if the argument contains a forbidden option, otherwise false
     */
    private boolean isForbiddenArgument(String arg) {
        if (isBlank(arg)) return false;

        String[] forbiddenOptions = {"-exec", "-delete", "-fprint"};

        for (String option : forbiddenOptions) {
            if (option.equals(arg) || arg.contains(option)) {
                log.debug("Blocked forbidden find option: '{}'", option);
                return true;
            }
        }

        return false;
    }

}
