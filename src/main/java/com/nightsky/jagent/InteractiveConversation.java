package com.nightsky.jagent;

import com.nightsky.jagent.assistant.AgentAssistant;
import com.nightsky.jagent.memory.CompactableChatMemory;
import com.nightsky.jagent.support.Console;

import org.apache.commons.io.IOUtils;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.nightsky.jagent.Constants.APP_NAME;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class InteractiveConversation implements ConversationCommand {

    public static final String EXIT_COMMAND = "/exit";
    public static final String CLEAR_COMMAND = "/clear";
    public static final String COMPACT_COMMAND = "/compact";

    private final Logger log;

    private final Console console;

    private AgentAssistant assistant;

    public InteractiveConversation(AgentAssistant assistant, Console console) {
        this.log = LoggerFactory.getLogger(getClass());
        this.assistant = assistant;
        this.console = console;
    }

    private String cleanUserInput(String s) {
        if (isBlank(s)) return "";
        else return s.trim();
    }

    @Override
    public void execute() {
        Terminal terminal = null;
        try {
            terminal = TerminalBuilder.builder().system(true).build();
            var reader = LineReaderBuilder.builder().terminal(terminal).build();

            do {
                var line = reader.readLine("%s> ".formatted(APP_NAME));
                var userInput = cleanUserInput(line);

                if (isBlank(userInput)) continue;

                if (CLEAR_COMMAND.equals(userInput.toLowerCase())) {
                    assistant.getChatMemory().clear();
                    continue;
                }

                if (COMPACT_COMMAND.equals(userInput.toLowerCase()) &&
                    (assistant.getChatMemory() instanceof CompactableChatMemory compactableChatMemory)
                ) {
                    compactableChatMemory.compact();
                    continue;
                }

                if (EXIT_COMMAND.equals(userInput.toLowerCase())) {
                    break;
                }

                console.printThoughts("Working...");

                var response = assistant.prompt(userInput);

                if (isNotBlank(response)) {
                    console.printf("%s%n", response);
                }
            } while (true);
        } catch (Exception e) {
            log.error("Fatal error occurred", e);
            IOUtils.closeQuietly(terminal);
        }
    }

}
