package com.nightsky.jagent.support;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

/**
 * Prints text to the console. This replaces the printing methods of the
 * static {@code SystemSupport} utility class. Callers receive the console
 * through the constructor, so tests can capture or substitute output.
 */
public class Console {

    private static final String DIM = "\u001B[2m";
    private static final String ITALIC = "\u001B[3m";
    private static final String RESET = "\u001B[0m";

    public void printf(String format, Object... args) {
        System.out.printf(format, args);
    }

    public void printThoughts(String thoughts) {
        if (isNotBlank(thoughts)) {
            System.out.println(DIM + ITALIC + thoughts + RESET);
        }
    }

}
