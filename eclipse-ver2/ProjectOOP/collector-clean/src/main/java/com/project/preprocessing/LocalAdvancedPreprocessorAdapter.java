package com.project.preprocessing;

import com.collector.domain.TextPreprocessor;
import com.project.preprocessing.AdvancedPreprocessor;

public class LocalAdvancedPreprocessorAdapter implements TextPreprocessor {

    private final AdvancedPreprocessor pre = new AdvancedPreprocessor();

    @Override
    public String process(String text) {
        return pre.process(text);
    }
}
