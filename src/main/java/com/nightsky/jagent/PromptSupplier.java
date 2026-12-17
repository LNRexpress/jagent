package com.nightsky.jagent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

import com.nightsky.jagent.support.Console;

import org.apache.commons.cli.CommandLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PromptSupplier implements Supplier<String> {

    private final Logger log;

    private final Console console;

    private CommandLine cmd;

    public PromptSupplier(CommandLine cmd, Console console) {
        this.log = LoggerFactory.getLogger(getClass());
        this.cmd = cmd;
        this.console = console;
    }

    @Override
    public String get() {
        if (cmd.hasOption("p")) {
            return cmd.getOptionValue("prompt");
        } else if (cmd.hasOption("pf")) {
            console.printThoughts("Reading prompt from file....");
            var promptFilePath = cmd.getOptionValue("prompt-file");
            try {
                var path = Path.of(promptFilePath);
                return Files.readString(path);
            } catch (Exception e) {
                log.error("Failed to read prompt file", e);
            }
        }

        return null;
    }

}
