package com.nightsky.jagent;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.chat.listener.ChatModelListener;

import com.nightsky.jagent.assistant.AgentAssistant;
import com.nightsky.jagent.assistant.AssistantFactory;
import com.nightsky.jagent.memory.ChatMemoryFactory;
import com.nightsky.jagent.model.ChatModelFactory;
import com.nightsky.jagent.support.CommandExecutor;
import com.nightsky.jagent.support.Console;

import java.util.LinkedList;
import java.util.List;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.help.HelpFormatter;

import static com.nightsky.jagent.Constants.APP_NAME;
import static com.nightsky.jagent.Constants.COMMAND_TIMEOUT_MILLIS;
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

    private static String extractPromptFrom(CommandLine commandLine, Console console) {
        return new PromptSupplier(commandLine, console).get();
    }

    private static List<ChatModelListener> asChatModelListenerList(ChatMemory chatMemory) {
        List<ChatModelListener> listeners = new LinkedList<>();

        if (chatMemory instanceof ChatModelListener listener) {
            listeners.add(listener);
        }

        return listeners;
    }

    public static void main(String [] args) {
        var options = new Options();
        addOptions(options);
        var commandLine = parseCommandLine(options, args);

        var console = new Console();
        var commandExecutor = new CommandExecutor(COMMAND_TIMEOUT_MILLIS);

        var prompt = extractPromptFrom(commandLine, console);

        var chatMemoryFactory = new ChatMemoryFactory(console);
        var chatMemory = chatMemoryFactory.get();

        var chatModelFactory = new ChatModelFactory(asChatModelListenerList(chatMemory));
        var chatModel = chatModelFactory.get();
        var assistantFactory = new AssistantFactory(chatModel, chatMemory, commandExecutor);
        var assistant = assistantFactory.get();
        var agentAssistant = new AgentAssistant(assistant, chatMemory);

        ConversationCommand command =
            (isBlank(prompt))
                ? new InteractiveConversation(agentAssistant, console)
                : new NonInteractiveConversation(agentAssistant, prompt, console);

        command.execute();
    }

}
