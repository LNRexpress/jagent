package com.nightsky.jagent;

import dev.langchain4j.memory.ChatMemory;

import com.nightsky.jagent.execution.ChatExecutor;
import com.nightsky.jagent.io.OutputRenderer;
import com.nightsky.jagent.memory.CompactableChatMemory;

import org.apache.commons.io.IOUtils;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.nightsky.jagent.Constants.APP_NAME;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class InteractiveConversation implements ConversationCommand {

    public static final String EXIT_COMMAND = "/exit";
    public static final String CLEAR_COMMAND = "/clear";
    public static final String COMPACT_COMMAND = "/compact";

    private final Logger log;

    private final OutputRenderer renderer;

    private final ChatExecutor chatExecutor;

    private final ChatMemory memory;

    public InteractiveConversation(ChatExecutor chatExecutor, OutputRenderer renderer, ChatMemory memory) {
        this.log = LoggerFactory.getLogger(getClass());
        this.chatExecutor = chatExecutor;
        this.renderer = renderer;
        this.memory = memory;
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
                    memory.clear();
                    continue;
                }

                if (COMPACT_COMMAND.equals(userInput.toLowerCase()) &&
                    (memory instanceof CompactableChatMemory compactableChatMemory)
                ) {
                    compactableChatMemory.compact();
                    continue;
                }

                if (EXIT_COMMAND.equals(userInput.toLowerCase())) {
                    break;
                }

                renderer.renderThoughts("Working...");
                chatExecutor.execute(userInput, renderer);
            } while (true);
        } catch (Exception e) {
            log.error("Fatal error occurred", e);
            IOUtils.closeQuietly(terminal);
        }
    }

}
