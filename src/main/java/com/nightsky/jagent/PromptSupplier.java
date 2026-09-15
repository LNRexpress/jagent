package com.nightsky.jagent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

import org.apache.commons.cli.CommandLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.nightsky.jagent.support.SystemSupport.printThoughts;

public class PromptSupplier implements Supplier<String> {

    private final Logger log;

    private CommandLine cmd;

    public PromptSupplier(CommandLine cmd) {
        this.log = LoggerFactory.getLogger(getClass());
        this.cmd = cmd;
    }

    @Override
    public String get() {
        if (cmd.hasOption("p")) {
            return cmd.getOptionValue("prompt");
        } else if (cmd.hasOption("pf")) {
            printThoughts("Reading prompt from file....");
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
