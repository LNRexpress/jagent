package com.nightsky.jagent;

import com.nightsky.jagent.assistant.AgentAssistant;
import com.nightsky.jagent.assistant.AssistantFactory;
import com.nightsky.jagent.memory.ChatMemoryFactory;
import com.nightsky.jagent.model.ChatModelFactory;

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

    private static String extractPromptFrom(CommandLine commandLine) {
        return new PromptSupplier(commandLine).get();
    }

    public static void main(String [] args) {
        var options = new Options();
        addOptions(options);
        var commandLine = parseCommandLine(options, args);
        var prompt = extractPromptFrom(commandLine);

        var chatModelFactory = new ChatModelFactory();
        var chatModel = chatModelFactory.get();
        var chatMemoryFactory = new ChatMemoryFactory();
        var chatMemory = chatMemoryFactory.get();
        var assistantFactory = new AssistantFactory(chatModel, chatMemory);
        var assistant = assistantFactory.get();
        var agentAssistant = new AgentAssistant(assistant, chatMemory);

        ConversationCommand command =
            (isBlank(prompt))
                ? new InteractiveConversation(agentAssistant)
                : new NonInteractiveConversation(agentAssistant, prompt);

        command.execute();
    }

}
