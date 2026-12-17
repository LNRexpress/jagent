package com.nightsky.jagent.support;

import java.io.ByteArrayOutputStream;

import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteWatchdog;
import org.apache.commons.exec.PumpStreamHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.commons.lang3.StringUtils.isBlank;

/**
 * Executes operating system commands. This replaces the static
 * {@code ExecutionSupport} utility class. Callers receive the executor
 * through the constructor, so tests can substitute or record behavior.
 */
public class CommandExecutor {

    private final Logger log = LoggerFactory.getLogger(CommandExecutor.class);

    private final long timeoutMillis;

    public CommandExecutor(long timeoutMillis) {
        this.timeoutMillis = timeoutMillis;
    }

    public String execute(CommandLine cmdLine, int expectedExitCode) {
        return execute(cmdLine, expectedExitCode, null);
    }

    public String execute(CommandLine cmdLine, int expectedExitCode, String errorMessage) {
        var watchdog = new ExecuteWatchdog(timeoutMillis);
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
