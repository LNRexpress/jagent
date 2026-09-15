package com.nightsky.jagent;

import dev.langchain4j.memory.ChatMemory;

import com.nightsky.jagent.assistant.Assistant;
import com.nightsky.jagent.memory.CompactableChatMemory;

import org.apache.commons.io.IOUtils;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.nightsky.jagent.Constants.APP_NAME;
import static com.nightsky.jagent.support.SystemSupport.printThoughts;
import static com.nightsky.jagent.support.SystemSupport.printf;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class InteractiveConversation implements ConversationCommand {

    public static final String EXIT_COMMAND = "/exit";
    public static final String CLEAR_COMMAND = "/clear";
    public static final String COMPACT_COMMAND = "/compact";

    private final Logger log;

    private Assistant assistant;

    private ChatMemory chatMemory;

    public InteractiveConversation(Assistant assistant, ChatMemory chatMemory) {
        this.log = LoggerFactory.getLogger(getClass());
        this.assistant = assistant;
        this.chatMemory = chatMemory;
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
                    chatMemory.clear();
                    continue;
                }

                if (COMPACT_COMMAND.equals(userInput.toLowerCase()) &&
                    (chatMemory instanceof CompactableChatMemory compactableChatMemory)
                ) {
                    compactableChatMemory.compact();
                    continue;
                }

                if (EXIT_COMMAND.equals(userInput.toLowerCase())) {
                    break;
                }

                printThoughts("Working...");

                var answer = assistant.chat(userInput);

                if (isNotBlank(answer)) {
                    printf("%s%n", answer);
                }

                // Echo the line back to the user
                // terminal.writer().println("You entered: " + line);
                // terminal.flush();
            } while (true);
        } catch (Exception e) {
            log.error("Fatal error occurred", e);
            IOUtils.closeQuietly(terminal);
        }
    }

}
