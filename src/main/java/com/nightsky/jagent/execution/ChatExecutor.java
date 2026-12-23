package com.nightsky.jagent.execution;

import com.nightsky.jagent.io.OutputRenderer;

public interface ChatExecutor {
    public void execute(String prompt, OutputRenderer renderer);
}
