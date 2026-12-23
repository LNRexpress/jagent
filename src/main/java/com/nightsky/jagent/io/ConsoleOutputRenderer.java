package com.nightsky.jagent.io;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ConsoleOutputRenderer implements OutputRenderer {

    private static final String DIM = "\u001B[2m";
    private static final String ITALIC = "\u001B[3m";
    private static final String RESET = "\u001B[0m";
    private static final String BOLD_RED = "\u001B[1;31m";
    private static final String RED = "\u001B[31m";

    private final Lock lock = new ReentrantLock();

    @Override
    public void renderError(String error) {
        lock.lock();
        try {
            if (isNotBlank(error)) {
                System.err.println(BOLD_RED + "ERROR: " + RESET + RED + error + RESET);
                System.err.flush();
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void renderError(Throwable error) {
        renderError(error.getMessage());
    }

    @Override
    public void renderResponse(String response) {
        lock.lock();
        try {
            if (isNotBlank(response)) {
                System.out.println(response);
                System.out.flush();
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void renderPartialResponse(String response) {
        lock.lock();
        try {
            System.out.print(response);
            System.out.flush();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void renderText(String format, Object... args) {
        lock.lock();
        try {
            System.out.printf(format, args);
            System.out.flush();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void renderPartialThoughts(String thoughts) {
        lock.lock();
        try {
            System.out.print(DIM + ITALIC + thoughts + RESET);
            System.out.flush();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void renderThoughts(String thoughts) {
        lock.lock();
        try {
            if (isNotBlank(thoughts)) {
                System.out.println(DIM + ITALIC + thoughts + RESET);
                System.out.flush();
            }
        } finally {
            lock.unlock();
        }
    }

}
