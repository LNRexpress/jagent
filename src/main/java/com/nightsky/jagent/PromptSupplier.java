package com.nightsky.jagent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

import com.nightsky.jagent.io.OutputRenderer;

import org.apache.commons.cli.CommandLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PromptSupplier implements Supplier<String> {

    private final Logger log;

    private final OutputRenderer renderer;

    private CommandLine cmd;

    public PromptSupplier(CommandLine cmd, OutputRenderer renderer) {
        this.log = LoggerFactory.getLogger(getClass());
        this.cmd = cmd;
        this.renderer = renderer;
    }

    @Override
    public String get() {
        if (cmd.hasOption("p")) {
            return cmd.getOptionValue("prompt");
        } else if (cmd.hasOption("pf")) {
            renderer.renderThoughts("Reading prompt from file....");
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
