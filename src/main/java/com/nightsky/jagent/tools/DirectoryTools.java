package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

import java.io.File;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.commons.lang3.StringUtils.isBlank;

public class DirectoryTools {

    private Logger log;

    public DirectoryTools() {
        this.log = LoggerFactory.getLogger(getClass());
    }

    @Tool("Creates a new directory on the file system.")
    public String createDirectory(
        @P(name = "directoryPath",
           description = "The path of the new directory. Any missing parent directories will be created as well.",
           required = true) String directoryPath
    ) {
        if (isBlank(directoryPath)) {
            return "[ERROR] The directoryPath parameter is required, but was blank.";
        }

        try {
            log.debug("Creating directory: {}", directoryPath);
            var d = new File(directoryPath);
            d.mkdirs();
            return "[SUCCESS] Directory created successfully at: '%s'".formatted(directoryPath);
        } catch (Exception e) {
            log.error("Failed to create directory: '%s'".formatted(directoryPath), e);
            return "[ERROR] Could not create directory: %s".formatted(e.getMessage());
        }
    }

    @Tool("Deletes a directory from the file system.")
    public String deleteDirectory(
        @P(name = "directoryPath",
           description = "The path of the directory that should be deleted.",
           required = true) String directoryPath
    ) {
        if (isBlank(directoryPath)) {
            return "[ERROR] The directoryPath parameter is required, but was blank.";
        }

        try {
            log.debug("Deleting directory: {}", directoryPath);
            var d = new File(directoryPath);
            if (d.delete()) {
                return "[SUCCESS] Directory deleted successfully: '%s'".formatted(directoryPath);
            } else {
                return "[ERROR] Directory could not be deleted: '%s'".formatted(directoryPath);
            }
        } catch (Exception e) {
            log.error("Failed to delete directory: '%s'".formatted(directoryPath), e);
            return "[ERROR] Could not delete directory: %s".formatted(e.getMessage());
        }
    }

    @Tool("Lists the contents of a directory on the file system.")
    public String listDirectoryContents(
        @P(name = "directoryPath",
           description = "The path of a directory",
           required = true) String directoryPath
    ) {
        if (isBlank(directoryPath)) {
            return "[ERROR] The directoryPath parameter is required, but was blank.";
        }

        var f = new File(directoryPath);

        if (!f.exists()) {
            return "[ERROR] '%s' does not exist.".formatted(directoryPath);
        }

        if (!f.isDirectory()) {
            return "[ERROR] '%s' is not a directory.".formatted(directoryPath);
        }

        log.debug("Listing contents of directory: {}", directoryPath);

        var listOfFiles = f.listFiles();
        var buf = new StringBuffer("");
        var pathSeparator = System.getProperty("file.separator");

        for (File file : listOfFiles) {
            if (file.isFile()) {
                buf.append(file.getName());
                buf.append("\n");
            }
            if (file.isDirectory()) {
                buf.append(file.getName());
                buf.append(pathSeparator);
                buf.append("\n");
            }
        }

        var result = buf.toString();

        if (isBlank(result)) {
            return "Directory is empty: '%s'".formatted(directoryPath);
        }

        return result;
    }

}
