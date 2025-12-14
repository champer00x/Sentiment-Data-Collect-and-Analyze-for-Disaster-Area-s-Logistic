package com.project.preprocessing;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AdvancedPreprocessor
 * - Load Vietnamese stopwords from resources (JAR-safe)
 * - Fallback safely if stopwords file is missing
 * - Never crashes the pipeline
 */
public class AdvancedPreprocessor implements IPreprocessor {

    private static final String STOPWORDS_RESOURCE = "vietnamese-stopwords.txt";
    private static final Set<String> STOP_WORDS = loadStopwords();

    private static Set<String> loadStopwords() {
        try (InputStream is = AdvancedPreprocessor.class
                .getClassLoader()
                .getResourceAsStream(STOPWORDS_RESOURCE)) {

            if (is == null) {
                System.err.println(
                    "[WARN] Stopwords file not found in resources (" 
                    + STOPWORDS_RESOURCE + "). Using EMPTY stopwords set."
                );
                return Collections.emptySet();
            }

            return new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines()
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .collect(Collectors.toSet());

        } catch (Exception e) {
            System.err.println(
                "[WARN] Failed to load stopwords. Using EMPTY stopwords set."
            );
            e.printStackTrace();
            return Collections.emptySet();
        }
    }

    @Override
    public String process(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }

        // Step 1: basic cleaning
        IPreprocessor basic = new SimplePreprocessor();
        String cleanedText = basic.process(rawText);

        if (cleanedText == null || cleanedText.isBlank()) {
            return "";
        }

        // Step 2: stopword filtering
        StringBuilder sb = new StringBuilder();
        for (String word : cleanedText.split("\\s+")) {
            if (!STOP_WORDS.contains(word.toLowerCase())) {
                sb.append(word).append(' ');
            }
        }

        return sb.toString().trim();
    }
}
