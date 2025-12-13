
package com.project.preprocessing;

public class SimplePreprocessor implements IPreprocessor {
	@Override
	public String process(String rawText) {
		String cleanedText = rawText;
		cleanedText = cleanedText.toLowerCase();
		cleanedText = cleanedText.replaceAll("((http|https|ftp)://|www\\.)\\S+", "");
		cleanedText = cleanedText.replaceAll("@[\\p{L}0-9_]+", ""); 
		cleanedText = cleanedText.replaceAll("#[\\p{L}0-9_]+", ""); 
		cleanedText = cleanedText.replaceAll("[^\\p{L}\\p{N}\\s.,!?'\"]", "");
		cleanedText = cleanedText.trim().replaceAll("\\s+", " ");
		return cleanedText;
	}

}
