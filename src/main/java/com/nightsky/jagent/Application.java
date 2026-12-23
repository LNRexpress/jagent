package com.nightsky.jagent;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.listener.ChatModelListener;

import com.nightsky.jagent.io.ConsoleOutputRenderer;
import com.nightsky.jagent.io.OutputRenderer;
import com.nightsky.jagent.memory.ChatMemoryFactory;
import com.nightsky.jagent.model.ChatModelFactory;
import com.nightsky.jagent.model.StreamingChatModelFactory;
import com.nightsky.jagent.observer.ThoughtPrinter;

import java.util.LinkedList;
import java.util.List;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.help.HelpFormatter;

import static com.nightsky.jagent.Constants.APP_NAME;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class Application {

    private static void addOptions(Options options) {
        options.addOption("p", "prompt", true, "The prompt to submit to the model.");
        options.addOption("pf", "prompt-file", true, "The path to a file containing the prompt to submit to the model.");
    }

    private static CommandLine parseCommandLine(Options options, String[] args) {
        var parser = new DefaultParser();
        var formatter = HelpFormatter.builder().get();

        try {
            return parser.parse(options, args);
        } catch (Exception e) {
            try { formatter.printHelp(APP_NAME, null, options, null, true); } catch (Exception ex) { }
            System.exit(1);
            return null;
        }
    }

    private static String extractPromptFrom(CommandLine commandLine, OutputRenderer renderer) {
        return new PromptSupplier(commandLine, renderer).get();
    }

    private static List<ChatModelListener> asChatModelListenerList(ChatMemory chatMemory) {
        List<ChatModelListener> listeners = new LinkedList<>();

        if (chatMemory instanceof ChatModelListener listener) {
            listeners.add(listener);
        }

        return listeners;
    }

    private static List<ChatModelListener> chatModelListeners(ChatMemory chatMemory, OutputRenderer renderer) {
        List<ChatModelListener> listeners = new LinkedList<>();
        listeners.add(new ThoughtPrinter(renderer));

        if (chatMemory instanceof ChatModelListener listener) {
            listeners.add(listener);
        }

        return listeners;
    }

    private static ConversationCommand blockingCommand(ChatMemory memory, OutputRenderer renderer, String prompt) {
        var model = new ChatModelFactory(chatModelListeners(memory, renderer)).get();
        var executor = new ChatExecutorFactory(model, null, memory).create(false);
        return () -> executor.execute(prompt, renderer);
    }

    private static ConversationCommand streamingCommand(ChatMemory memory, OutputRenderer renderer) {
        var model = new StreamingChatModelFactory(asChatModelListenerList(memory)).get();
        var executor = new ChatExecutorFactory(null, model, memory).create(true);
        return new InteractiveConversation(executor, renderer, memory);
    }

    public static void main(String [] args) {
        var options = new Options();
        addOptions(options);
        var commandLine = parseCommandLine(options, args);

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

        command.execute();
    }

}
