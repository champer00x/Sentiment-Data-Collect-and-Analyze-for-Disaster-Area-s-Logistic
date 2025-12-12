package com.project.preprocessing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AdvancedPreprocessor implements IPreprocessor {
	private static final Set<String> STOP_WORDS;

	private static final String STOPWORDS_FILE_PATH = "src\\main\\resources\\vietnamese-stopwords.txt";

	static {
		STOP_WORDS = loadStopwords();
	}

	private static Set<String> loadStopwords() {
		try {
			List<String> lines = Files.readAllLines(Paths.get(STOPWORDS_FILE_PATH));
			return lines.stream().map(String::trim).map(String::toLowerCase).collect(Collectors.toSet());

		} catch (IOException e) {
			System.err.println("Lỗi: Không thể đọc file stopwords tại: " + STOPWORDS_FILE_PATH);
			e.printStackTrace();
			return Collections.emptySet();
		}
	}

	@Override
	public String process(String rawText) {
		IPreprocessor simIPreprocessor = new SimplePreprocessor();
		String cleanedText = simIPreprocessor.process(rawText);
		List<String> words = Arrays.asList(cleanedText.split("\\s+"));
		List<String> filteredWords = words.stream().filter(word -> !STOP_WORDS.contains(word.toLowerCase()))
				.collect(Collectors.toList());

		String finalResult = String.join(" ", filteredWords);
		return finalResult.trim();
	}

}