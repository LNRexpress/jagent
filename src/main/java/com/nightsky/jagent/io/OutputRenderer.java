package com.nightsky.jagent.io;

public interface OutputRenderer {
    public void renderError(String error);
    public void renderError(Throwable error);
    public void renderPartialResponse(String response);
    public void renderResponse(String response);
    public void renderText(String format, Object... args);
    public void renderPartialThoughts(String thoughts);
    public void renderThoughts(String thoughts);
}
