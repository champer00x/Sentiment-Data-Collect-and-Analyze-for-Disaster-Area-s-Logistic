package com.app.config;

/**
 * Application-wide constants and configuration values.
 * Centralized location for all magic strings and numbers.
 */
public final class AppConstants {
    
    private AppConstants() {
    }
    public static final String DEFAULT_INPUT_FILE =
            "C:\\Users\\ADMIN\\eclipse-ver2\\ProjectOOP\\collector-clean\\cleaned_themkey.csv";

    public static final String DEFAULT_OUTPUT_FILE = "output.csv";
    public static final String CSV_EXTENSION = "*.csv";
    public static final String CSV_DESCRIPTION = "CSV Files";
    public static final String PYTHON_DIR = "python";
    public static final String PYTHON_ENV_VAR = "PYTHON_CMD";
    public static final String VENV_DIR = ".venv";
    public static final String VENV_BIN_UNIX = "bin/python";
    public static final String VENV_BIN_WINDOWS = "Scripts/python.exe";
    public static final int PYTHON_TIMEOUT_SECONDS = 600; 
    public static final String DEFAULT_TEXT_COLUMN = "cleaned_body";
    public static final String[] DATE_COLUMN_PATTERNS = {
        "createdat", "created_at", "date", "time", "ngày", "thời gian"
    };
    public static final String[] TEXT_COLUMN_PATTERNS = {
        "cleaned_body", "text", "content", "body", "nội dung"
    };
    public static final String[] KEYWORD_COLUMN_PATTERNS = {
        "keyword", "từ khóa"
    };
    public static final String[] SENTIMENT_COLUMN_PATTERNS = {
        "sentiment", "cảm xúc"
    };
    public static final String[] CATEGORY_COLUMN_PATTERNS = {
        "category", "danh mục", "chủ đề"
    };
    
    // ==================== UI Settings ====================
    public static final int PREVIEW_LINE_LIMIT = 15;
    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 800;
    public static final String APP_TITLE = "Sentiment & Category Analysis";
    
    // ==================== Chart Types ====================
    public static final String CHART_PIE = "Sentiment Overview (Pie)";
    public static final String CHART_CATEGORY_BAR = "Category Mentions (Bar)";
    public static final String CHART_SENTIMENT_TIME = "Sentiment Overtime (Line)";
    public static final String CHART_SENTIMENT_BAR = "Sentiment Distribution (Bar)";
    public static final String CHART_CATEGORY_PIE = "Category Distribution (Pie)";
    public static final String CHART_CATEGORY_TIME = "Category Overtime (Line)";
    
    public static final String[] CHART_TYPES = {
        CHART_PIE, CHART_SENTIMENT_BAR, CHART_CATEGORY_BAR, CHART_CATEGORY_PIE, CHART_SENTIMENT_TIME, CHART_CATEGORY_TIME
    };
    
    // ==================== Sentiment Labels ====================
    public static final String SENTIMENT_POSITIVE = "Positive";
    public static final String SENTIMENT_NEUTRAL = "Neutral";
    public static final String SENTIMENT_NEGATIVE = "Negative";
    public static final String SENTIMENT_UNKNOWN = "Unknown";
    
    // ==================== Progress Messages ====================
    public static final String STATUS_READY = "Ready";
    public static final String STATUS_STARTING = "Starting";
    public static final String STATUS_PROCESSING = "Processing";
    public static final String STATUS_ANALYZING = "Analyzing";
    public static final String STATUS_LOADING = "Loading";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_FAILED = "Failed!";
    public static final String STATUS_CANCELLED = "⏹ Cancelled";
    public static final String STATUS_ERROR = "Error!";
    
    // ==================== Progress Percentages ====================
    public static final double PROGRESS_INIT = 0.0;
    public static final double PROGRESS_MODELS_LOADING = 0.2;
    public static final double PROGRESS_ANALYSIS_START = 0.2;
    public static final double PROGRESS_ANALYSIS_END = 0.8;
    public static final double PROGRESS_FINALIZING = 0.9;
    public static final double PROGRESS_COMPLETE = 1.0;
}
