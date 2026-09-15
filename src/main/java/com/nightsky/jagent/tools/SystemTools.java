package com.nightsky.jagent.tools;

import dev.langchain4j.agent.tool.Tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SystemTools {

    private Logger log;

    public SystemTools() {
        this.log = LoggerFactory.getLogger(getClass());
    }

    @Tool("Provides the name of the operating system on which the agent is running")
    public String operatingSystem() {
        String os = System.getProperty("os.name");
        log.debug("Providing OS name: '{}'", os);
        return os;
    }

}
