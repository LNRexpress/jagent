package com.nightsky.jagent;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.listener.ChatModelListener;

import com.nightsky.jagent.io.ConsoleOutputRenderer;
import com.nightsky.jagent.io.OutputRenderer;
import com.nightsky.jagent.memory.ChatMemoryFactory;
import com.nightsky.jagent.model.ChatModelFactory;
import com.nightsky.jagent.model.StreamingChatModelFactory;
import com.nightsky.jagent.observer.ThoughtPrinter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.help.HelpFormatter;

import static com.nightsky.jagent.Constants.APP_NAME;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class Application {

    private static final int SC_SUCCESS = 0;
    private static final int SC_FAILURE = 1;

    private static void addOptions(Options options) {
        options.addOption("p", "prompt", true, "The prompt to submit to the model.");
        options.addOption("pf", "prompt-file", true, "The path to a file containing the prompt to submit to the model.");
    }

    private static Optional<CommandLine> parseOrReport(Options options, String[] args) {
        try {
            return Optional.of(new DefaultParser().parse(options, args));
        } catch (ParseException e) {
            // A failed parse is a usage error, not a crash: show help and exit 1.
            printHelp(options);
            return Optional.empty();
        }
    }

    private static void printHelp(Options options) {
        var formatter = HelpFormatter.builder().get();
        try {
            formatter.printHelp(APP_NAME, null, options, null, true);
        } catch (IOException e) {
            // Help is best-effort; a print failure must not mask the parse error.
        }
    }

    private static String extractPromptFrom(CommandLine commandLine, OutputRenderer renderer) {
        return new PromptSupplier(commandLine, renderer).get();
    }

    private static List<ChatModelListener> chatModelListeners(ChatMemory chatMemory, OutputRenderer renderer, boolean includeThoughtPrinter) {
        List<ChatModelListener> listeners = new ArrayList<>();

        // Streaming already renders partial thoughts via onPartialThinking.
        // ThoughtPrinter would duplicate that output.
        if (includeThoughtPrinter) {
            listeners.add(new ThoughtPrinter(renderer));
        }

        if (chatMemory instanceof ChatModelListener listener) {
            listeners.add(listener);
        }

        return List.copyOf(listeners);
    }

    private static ConversationCommand blockingCommand(ChatMemory memory, OutputRenderer renderer, String prompt) {
        var model = new ChatModelFactory(chatModelListeners(memory, renderer, true)).get();
        var executor = new ChatExecutorFactory(memory).createBlocking(model);
        return () -> executor.execute(prompt, renderer);
    }

    private static ConversationCommand streamingCommand(ChatMemory memory, OutputRenderer renderer) {
        var model = new StreamingChatModelFactory(chatModelListeners(memory, renderer, false)).get();
        var executor = new ChatExecutorFactory(memory).createStreaming(model);
        return new InteractiveConversation(executor, renderer, memory);
    }

    private static int run(String[] args) {
        var options = new Options();
        addOptions(options);

        Optional<CommandLine> parsed = parseOrReport(options, args);
        if (parsed.isEmpty()) {
            return SC_FAILURE;
        }

        CommandLine commandLine = parsed.get();
        var renderer = new ConsoleOutputRenderer();
        var prompt = extractPromptFrom(commandLine, renderer);

        // Initialize chat memory
        var chatMemoryFactory = new ChatMemoryFactory();
        var chatMemory = chatMemoryFactory.get();

        ConversationCommand command;
        if (isBlank(prompt)) {
            command = streamingCommand(chatMemory, renderer);
        } else {
            command = blockingCommand(chatMemory, renderer, prompt);
        }

        try {
            command.execute();
            return SC_SUCCESS;
        } catch (Exception e) {
            // A runtime failure during execution is not a usage error;
            // report it cleanly so the user sees a message, not a stack trace.
            renderer.renderError(e);
            return SC_FAILURE;
        }
    }

    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != SC_SUCCESS) {
            System.exit(exitCode);
        }
    }

}
