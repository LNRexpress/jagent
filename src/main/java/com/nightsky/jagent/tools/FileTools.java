package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;

import org.bitbucket.cowwoc.diffmatchpatch.DiffMatchPatch;
import org.bitbucket.cowwoc.diffmatchpatch.DiffMatchPatch.Diff;
import org.bitbucket.cowwoc.diffmatchpatch.DiffMatchPatch.Patch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.commons.lang3.StringUtils.isBlank;

public class FileTools {

    private Logger log;

    public FileTools() {
        this.log = LoggerFactory.getLogger(getClass());
    }

    @Tool("Reads a file from the file system")
    public String readFile(
        @P(name = "filePath",
           description = "The path of the file on the user's system that should be read.",
           required = true) String filePath
    ) {
        if (isBlank(filePath)) {
            return "[ERROR] The filePath parameter is required, but was blank.";
        }

        try {
            log.debug("Reading file: {}", filePath);
            return Files.readString(Path.of(filePath));
        } catch (Exception e) {
            log.error("Failed to read file: '%s'".formatted(filePath), e);
            return "[ERROR] Cannot read file: %s".formatted(e.getMessage());
        }
    }

    @Tool("Writes to a file on the file system. If the file already exists, the file is completely overwritten.")
    public String writeFile(
        @P(name = "filePath",
           description = "The path on the user's system to the file that should be written to.",
           required = true) String filePath,
        @P(name = "content",
           description = "The content that should be written to the file",
           required = true) String content
    ) {
        if (isBlank(filePath)) {
            return "[ERROR] The filePath parameter is required, but was blank.";
        }

        // TODO: add a permission check / user confirmation callback here

        try {
            log.debug("Writing file: {}", filePath);
            Files.writeString(Path.of(filePath), content);
            return "[SUCCESS] File written successfully to: '%s'".formatted(filePath);
        } catch (IOException e) {
            log.error("Failed to write file: '%s'".formatted(filePath), e);
            return "[ERROR] Could not write file: %s".formatted(e.getMessage());
        }
    }

    @Tool("Deletes a file from the file system")
    public String deleteFile(
        @P(name = "filePath",
           description = "The path of the file on the user's system that should be deleted.",
           required = true) String filePath
    ) {
        if (isBlank(filePath)) {
            return "[ERROR] The filePath parameter is required, but was blank.";
        }

        // TODO: add a permission check / user confirmation callback here

        try {
            log.debug("Deleting file: {}", filePath);
            if (Files.deleteIfExists(Path.of(filePath))) {
                return "[SUCCESS] File deleted successfully: '%s'".formatted(filePath);
            } else {
                return "[ERROR] File could not be deleted. It does not exist.";
            }
        } catch (Exception e) {
            log.error("Failed to delete file: '%s'".formatted(filePath), e);
            return "[ERROR] Cannot delete file: %s".formatted(e.getMessage());
        }
    }

    @Tool("Updates, or patches, a text file. Use this tool when only a small section, or snippet, of a text file needs to be changed.")
    public String updateTextFile(
        @P(name = "filePath",
           description = "The path of the file that should be upated / patched / changed.",
           required = true) String filePath,
        @P(name = "oldText",
           description = "The text in the file that should be updated / patched / changed. This is used to locate the position in the file where the changes should be applied. The caller shall include enough context around the edit location for the tool to locate the proper edit location.",
           required = true) String oldText,
        @P(name = "newText",
           description = "The text that should replace the old text. The entirety of `oldText` will be replaced with 'newText' in the file.",
           required = true) String newText
    ) {
        if (isBlank(filePath)) {
            return "[ERROR] The filePath parameter is required, but was blank.";
        }

        if (isBlank(oldText)) {
            return "[ERROR] The oldText parameter is required, but was blank.";
        }

        if (isBlank(newText)) {
            return "[ERROR] The newText parameter is required, but was blank.";
        }

        var f = new File(filePath);

        if (!f.exists()) {
            return "[ERROR] '%s' does not exist.".formatted(filePath);
        }

        if (!f.isFile()) {
            return "[ERROR] '%s' is not a file.".formatted(filePath);
        }

        log.debug("Patching file: '{}'", filePath);

        try {
            var dmp = new DiffMatchPatch();
            LinkedList<Diff> diffs = dmp.diffMain(oldText, newText);
            LinkedList<Patch> patches = dmp.patchMake(oldText, diffs);

            var fileContents = Files.readString(Path.of(filePath));
            int offset = fileContents.indexOf(oldText);

            for (Patch p : patches) {
                p.start1 += offset;
                p.start2 += offset;
            }

            Object[] results = dmp.patchApply(patches, fileContents);
            String patchedSource = (String) results[0];
            boolean[] applied = (boolean[]) results[1];

            boolean successful = true;
            for (int i = 0; i < applied.length; i++) {
                if (!applied[i]) {
                    successful = false;
                }
            }

            if (!successful) {
                throw new Exception("Failed to apply patch.");
            }

            log.debug("File patched successfully: '{}'", filePath);

            Files.writeString(Path.of(filePath), patchedSource);
            return "[SUCCESS] '%s' updated successfully".formatted(filePath);
        } catch (Exception e) {
            log.error("Failed to update file: '%s'".formatted(filePath), e);
            return "[ERROR] Failed to update file: %s".formatted(e.getMessage());
        }
    }

}
