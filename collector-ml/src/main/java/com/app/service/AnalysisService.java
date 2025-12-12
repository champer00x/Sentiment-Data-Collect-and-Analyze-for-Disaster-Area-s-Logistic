package com.app.service;

import com.app.config.AppConstants;
import com.app.model.AnalysisResult;
import com.app.model.DataRow;
import com.app.util.CSVParser;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Service for managing the analysis workflow.
 * Coordinates between Python execution and result processing.
 */
public class AnalysisService {
    
    private final PythonService pythonService;
    private AnalysisResult lastResult;
    private volatile boolean cancelRequested;
    private volatile boolean isPaused;
    
    public AnalysisService(String projectRoot) {
        this.pythonService = new PythonService(projectRoot);
        this.cancelRequested = false;
        this.isPaused = false;
    }
    
    /**
     * Set paused state
     */
    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }
    
    /**
     * Check if analysis is paused
     */
    public boolean isPaused() {
        return isPaused;
    }

    /**
     * Run analysis asynchronously with callbacks
     */
    public void runAnalysisAsync(String inputFile, String outputFile,
                                  Consumer<Double> progressCallback,
                                  BiConsumer<String, String> statusCallback,
                                  Consumer<AnalysisResult> successCallback,
                                  Consumer<String> errorCallback) {
        runAnalysisAsync(inputFile, outputFile, progressCallback, statusCallback, 
                         successCallback, errorCallback, null);
    }
    
    /**
     * Run analysis asynchronously with callbacks including log callback
     */
    public void runAnalysisAsync(String inputFile, String outputFile,
                                  Consumer<Double> progressCallback,
                                  BiConsumer<String, String> statusCallback,
                                  Consumer<AnalysisResult> successCallback,
                                  Consumer<String> errorCallback,
                                  Consumer<String> logCallback) {
        
        cancelRequested = false;
        
        new Thread(() -> {
            try {
                runAnalysisInternal(inputFile, outputFile, progressCallback, 
                                   statusCallback, successCallback, errorCallback, logCallback);
            } catch (Exception e) {
                errorCallback.accept(e.getMessage());
            }
        }, "Analysis-Thread").start();
    }
    
    private void runAnalysisInternal(String inputFile, String outputFile,
                                      Consumer<Double> progressCallback,
                                      BiConsumer<String, String> statusCallback,
                                      Consumer<AnalysisResult> successCallback,
                                      Consumer<String> errorCallback) {
        runAnalysisInternal(inputFile, outputFile, progressCallback, statusCallback, 
                           successCallback, errorCallback, null);
    }
    
    private void runAnalysisInternal(String inputFile, String outputFile,
                                      Consumer<Double> progressCallback,
                                      BiConsumer<String, String> statusCallback,
                                      Consumer<AnalysisResult> successCallback,
                                      Consumer<String> errorCallback,
                                      Consumer<String> logCallback) {
        
        // Stage 1: Initialize
        statusCallback.accept(AppConstants.STATUS_STARTING, "Preparing analysis...");
        progressCallback.accept(AppConstants.PROGRESS_INIT);
        if (logCallback != null) logCallback.accept("📋 Preparing analysis...");
        
        if (cancelRequested) {
            statusCallback.accept(AppConstants.STATUS_CANCELLED, "Analysis cancelled by user");
            return;
        }
        
        // Stage 2: Run Python model
        statusCallback.accept(AppConstants.STATUS_PROCESSING, "Loading ML models...");
        progressCallback.accept(AppConstants.PROGRESS_MODELS_LOADING);
        if (logCallback != null) logCallback.accept("🔄 Loading ML models...");
        
        boolean success = pythonService.runAnalysis(inputFile, outputFile, 
            AppConstants.DEFAULT_TEXT_COLUMN,
            (percentage, detail) -> {
                double progress = AppConstants.PROGRESS_ANALYSIS_START + 
                    (percentage / 100.0) * (AppConstants.PROGRESS_ANALYSIS_END - AppConstants.PROGRESS_ANALYSIS_START);
                progressCallback.accept(progress);
                statusCallback.accept(AppConstants.STATUS_ANALYZING, "Processing: " + percentage + "%");
            },
            logCallback);  // Pass log callback to Python service
        
        if (cancelRequested) {
            statusCallback.accept(AppConstants.STATUS_CANCELLED, "Analysis cancelled by user");
            return;
        }
        
        if (!success) {
            errorCallback.accept("Python analysis failed. Check console for details.");
            return;
        }
        
        // Stage 3: Load results
        statusCallback.accept(AppConstants.STATUS_LOADING, "Reading results...");
        progressCallback.accept(AppConstants.PROGRESS_FINALIZING);
        if (logCallback != null) logCallback.accept("📊 Loading results into table...");
        
        try {
            List<DataRow> rows = CSVParser.readCSV(outputFile);
            lastResult = new AnalysisResult(rows);
            
            progressCallback.accept(AppConstants.PROGRESS_COMPLETE);
            statusCallback.accept(AppConstants.STATUS_COMPLETED, "Analyzed " + rows.size() + " rows");
            if (logCallback != null) logCallback.accept("✅ Loaded " + rows.size() + " rows successfully!");
            successCallback.accept(lastResult);
            
        } catch (IOException e) {
            if (logCallback != null) logCallback.accept("❌ Error reading results: " + e.getMessage());
            errorCallback.accept("Failed to read results: " + e.getMessage());
        }
    }

    /**
     * Cancel the current analysis
     */
    public void cancelAnalysis() {
        cancelRequested = true;
        isPaused = false;
        pythonService.cancelCurrentRun();
    }

    /**
     * Check if analysis is currently running
     */
    public boolean isRunning() {
        return pythonService.isRunning();
    }

    /**
     * Filter results by date range
     */
    public AnalysisResult filterByDateRange(LocalDate startDate, LocalDate endDate) {
        if (lastResult == null || lastResult.isEmpty()) {
            return lastResult;
        }
        
        List<DataRow> filtered = lastResult.getRows().stream()
            .filter(row -> {
                LocalDate rowDate = row.getParsedDate();
                if (rowDate == null) return false;
                if (startDate != null && rowDate.isBefore(startDate)) return false;
                if (endDate != null && rowDate.isAfter(endDate)) return false;
                return true;
            })
            .collect(Collectors.toList());
        
        return new AnalysisResult(filtered);
    }

    /**
     * Get the last analysis result (unfiltered)
     */
    public AnalysisResult getLastResult() {
        return lastResult;
    }

    /**
     * Clear the last result
     */
    public void clearResult() {
        lastResult = null;
    }

    /**
     * Check if Python is available
     */
    public static boolean isPythonAvailable() {
        return PythonService.isPythonAvailable();
    }

    /**
     * Get Python version
     */
    public static String getPythonVersion() {
        return PythonService.getPythonVersion();
    }
}
