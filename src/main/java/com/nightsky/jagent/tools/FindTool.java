package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.SearchBehavior;
import dev.langchain4j.agent.tool.Tool;

import org.apache.commons.exec.CommandLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.nightsky.jagent.support.ExecutionSupport.executeCommand;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class FindTool {

    private Logger log;

    public FindTool() {
        this.log = LoggerFactory.getLogger(getClass());
    }

    @Tool(
        value = "Executes the `find` command",
        searchBehavior = SearchBehavior.ALWAYS_VISIBLE
    )
    public String find(
        @P(name = "arguments",
           description = "The arguments to supply to the `find` command. This parameter is an array, and each `find` argument shall be its own element in this parameter array. Note that the '-exec' option is not permitted.",
           required = true) String ... arguments
    ) {
        var cmdLine = new CommandLine("find");

        for (String arg : arguments) {
            if ("-exec".equals(arg) || (isNotBlank(arg) && arg.contains("-exec"))) {
                return "[ERROR] '-exec' option is not permitted.";
            }
            cmdLine.addArgument(arg);
        }

        log.debug("Executing find: {}", cmdLine);

        return executeCommand(cmdLine, 0);
    }

}
