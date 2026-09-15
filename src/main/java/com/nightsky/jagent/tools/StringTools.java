package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.Tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StringTools {

    private Logger log;

    public StringTools() {
        this.log = LoggerFactory.getLogger(getClass());
    }

    @Tool("Calculates the length of a string")
    public int stringLength(String s) {
        log.debug("Called stringLength with s='{}'", s);
        return s.length();
    }

}
