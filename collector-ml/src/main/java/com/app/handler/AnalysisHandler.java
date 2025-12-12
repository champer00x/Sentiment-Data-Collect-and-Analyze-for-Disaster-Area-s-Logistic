package com.app.handler;

import com.app.model.AnalysisResult;
import com.app.service.AnalysisService;
import com.collector.domain.EventBus;   // core bus (NO JavaFX)
import com.collector.domain.EventType;
import com.collector.domain.ProgressData;
import com.collector.domain.StatusData;
import com.collector.domain.ProgressData;

public class AnalysisHandler {

    private final AnalysisService analysisService;
    private volatile boolean isPaused = false;

    public AnalysisHandler(String projectRoot) {
        this.analysisService = new AnalysisService(projectRoot);
    }

    public void startAnalysis(String inputFile, String outputFile) {
        if (analysisService.isRunning()) {
            EventBus.getInstance().publish(EventType.UI_SHOW_INFO,
                    "Analysis is already running. Please stop it first.");
            return;
        }

        isPaused = false;

        EventBus.getInstance().publish(EventType.ANALYSIS_STARTED, inputFile);
        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "═══════════════════════════════════════");
        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "Starting Analysis...");

        analysisService.runAnalysisAsync(
                inputFile,
                outputFile,
                this::onProgress,
                this::onStatus,
                this::onSuccess,
                this::onError,
                this::onLog
        );
    }

    public void stopAnalysis() {
        analysisService.cancelAnalysis();
        isPaused = false;
        EventBus.getInstance().publish(EventType.ANALYSIS_STOPPED, null);
        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "Analysis cancelled by user");
    }

    public void togglePause() {
        isPaused = !isPaused;
        analysisService.setPaused(isPaused);

        if (isPaused) {
            EventBus.getInstance().publish(EventType.ANALYSIS_PAUSED, null);
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "Analysis paused");
        } else {
            EventBus.getInstance().publish(EventType.ANALYSIS_RESUMED, null);
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "Analysis resumed");
        }
    }

    public boolean isPaused() {
        return isPaused;
    }

    public boolean isRunning() {
        return analysisService.isRunning();
    }

    public AnalysisResult getLastResult() {
        return analysisService.getLastResult();
    }

    public AnalysisResult filterByDateRange(java.time.LocalDate start, java.time.LocalDate end) {
        return analysisService.filterByDateRange(start, end);
    }

    // ==================== Callbacks ====================

    

    private void onProgress(Double progress) {
        EventBus.getInstance().publish(EventType.UI_PROGRESS_UPDATE, progress);
        EventBus.getInstance().publish(EventType.ANALYSIS_PROGRESS,
                new ProgressData(progress, "Processing..."));
    }

    private void onStatus(String status, String detail) {
        EventBus.getInstance().publish(EventType.ANALYSIS_STATUS,
                new StatusData(status, false));
    }


    private void onSuccess(AnalysisResult result) {
        EventBus.getInstance().publish(EventType.ANALYSIS_COMPLETED, result.getRows());
        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE,
                "✅ Analysis completed! " + result.getTotalCount() + " records processed.");
    }

    private void onError(String errorMessage) {
        EventBus.getInstance().publish(EventType.ANALYSIS_FAILED, errorMessage);
        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "Error: " + errorMessage);
    }

    private void onLog(String message) {
        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, message);
    }

    // ==================== Static Methods ====================

    public static boolean isPythonAvailable() {
        return AnalysisService.isPythonAvailable();
    }

    public static String getPythonVersion() {
        return AnalysisService.getPythonVersion();
    }
}
