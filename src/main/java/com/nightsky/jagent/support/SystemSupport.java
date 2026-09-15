package com.nightsky.jagent.support;

import java.util.Locale;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

public class SystemSupport {

    private static final String OS = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);
    private static final String DIM = "\u001B[2m";
    private static final String ITALIC = "\u001B[3m";
    private static final String RESET = "\u001B[0m";

    public static void printf(String format, Object... args) {
        System.out.printf(format, args);
    }

    public static void printThoughts(String thoughts) {
        if (isNotBlank(thoughts)) {
            System.out.println(DIM + ITALIC + thoughts + RESET);
        }
    }

    public static boolean isWindows() {
        return OS.contains("win");
    }

    public static boolean isMac() {
        return OS.contains("mac");
    }

    public static boolean isUnix() {
        return OS.contains("nix") || OS.contains("nux") || OS.contains("aix");
    }

}
