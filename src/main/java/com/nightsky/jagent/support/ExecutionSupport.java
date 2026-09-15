package com.nightsky.jagent.support;

import java.io.ByteArrayOutputStream;

import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteWatchdog;
import org.apache.commons.exec.PumpStreamHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.commons.lang3.StringUtils.isBlank;

public class ExecutionSupport {

    private static Logger log = LoggerFactory.getLogger(ExecutionSupport.class);

    private static final long COMMAND_TIMEOUT_MILLIS = 3 * 1000L; // 3 seconds

    public static String executeCommand(CommandLine cmdLine, int expectedExitCode) {
        return executeCommand(cmdLine, expectedExitCode, null);
    }

    public static String executeCommand(CommandLine cmdLine, int expectedExitCode, String errorMessage) {
        var watchdog = new ExecuteWatchdog(COMMAND_TIMEOUT_MILLIS);
        var out = new ByteArrayOutputStream();
        var err = new ByteArrayOutputStream();
        var streamHandler = new PumpStreamHandler(out, err);

        var exec = new DefaultExecutor();
        exec.setExitValue(expectedExitCode);
        exec.setWatchdog(watchdog);
        exec.setStreamHandler(streamHandler);

        try {
            exec.execute(cmdLine);
            return out.toString();
        } catch (Exception e) {
            if (isBlank(errorMessage)) {
                String errMesg = err.toString();
                log.error("Command execution failed: {}", errMesg, e);
                return errMesg;
            } else {
                log.error("Command execution failed", e);
                return errorMessage;
            }
        }
    }

}
