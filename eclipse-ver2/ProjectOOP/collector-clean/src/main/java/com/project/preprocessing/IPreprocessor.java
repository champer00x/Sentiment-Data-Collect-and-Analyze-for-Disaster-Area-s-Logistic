package com.project.preprocessing;

public interface IPreprocessor {
	// Tất cả bộ processor nào cũng phải có phương thức process
	String process(String rawText);
}