package com.app.service;

import com.app.config.AppConstants;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

/**
 * Service for executing Python scripts from Java.
 * Handles Python environment detection and process management.
 */
public class PythonService {
    
    private final String pythonCmd;
    private final String projectRoot;
    private final Object processLock = new Object();
    private Process currentProcess;
    
    public PythonService(String projectRoot) {
        this.projectRoot = projectRoot;
        this.pythonCmd = detectPythonCommand();
    }
    
    /**
     * Execute Python model for CSV analysis (simple version)
     */
    public boolean runAnalysis(String inputCsv, String outputCsv) {
        return runAnalysis(inputCsv, outputCsv, AppConstants.DEFAULT_TEXT_COLUMN, null);
    }
    
    /**
     * Execute Python model with progress callback
     */
    public boolean runAnalysis(String inputCsv, String outputCsv, String textColumn, 
                               BiConsumer<Integer, String> progressCallback) {
        return runAnalysis(inputCsv, outputCsv, textColumn, progressCallback, null);
    }
    
    /**
     * Execute Python model with progress and log callbacks
     */
    public boolean runAnalysis(String inputCsv, String outputCsv, String textColumn, 
                               BiConsumer<Integer, String> progressCallback,
                               java.util.function.Consumer<String> logCallback) {
    	
        try {
            logInfo("Starting model analysis...");
            logInfo("   Input:  " + inputCsv);
            logInfo("   Output: " + outputCsv);
            
            if (logCallback != null) {
                logCallback.accept("🚀 Starting analysis...");
                logCallback.accept("📂 Input: " + inputCsv);
            }
            
            Path pyDir = Paths.get(projectRoot, "collector-ml", "python");
            String scriptPath = pyDir.resolve("run_model.py").toString();

            ProcessBuilder pb = new ProcessBuilder(
                pythonCmd,
                scriptPath,
                inputCsv,
                outputCsv,
                "--text-column", textColumn
            );

            pb.directory(pyDir.toFile());       
            pb.redirectErrorStream(true);
            System.out.println(">>> scriptPath = " + scriptPath);
            System.out.println(">>> workDir    = " + pb.directory());
            System.out.println(">>> cmd        = " + pb.command());
            System.out.println(">>> PythonService loaded from = " +
                    this.getClass().getProtectionDomain().getCodeSource().getLocation());





            
            Process process = pb.start();
            setCurrentProcess(process);
            
            // Read output in real-time
            boolean success = readProcessOutput(process, progressCallback, logCallback);
            
            // Wait for completion
            boolean finished = process.waitFor(AppConstants.PYTHON_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            
            if (!finished) {
                process.destroy();
                logError("Python process timeout!");
                if (logCallback != null) logCallback.accept("❌ Timeout! Process took too long.");
                clearCurrentProcess();
                return false;
            }
            
            int exitCode = process.exitValue();
            clearCurrentProcess();
            
            if (exitCode == 0) {
                logInfo("Python analysis completed successfully!");
                if (logCallback != null) logCallback.accept("✅ Analysis completed successfully!");
                return success;
            } else {
                logError("Python process failed with exit code: " + exitCode);
                if (logCallback != null) logCallback.accept("❌ Process failed with code: " + exitCode);
                return false;
            }
            
        } catch (Exception e) {
            logError("Error running Python: " + e.getMessage());
            if (logCallback != null) logCallback.accept("❌ Error: " + e.getMessage());
            clearCurrentProcess();
            return false;
        }
    }

    /**
     * Cancel the currently running Python process
     */
    public void cancelCurrentRun() {
        synchronized (processLock) {
            if (currentProcess != null) {
                currentProcess.destroy();
            }
        }
    }
    
    /**
     * Check if current process is still running
     */
    public boolean isRunning() {
        synchronized (processLock) {
            return currentProcess != null && currentProcess.isAlive();
        }
    }

    // ==================== Static Methods ====================
    
    /**
     * Check if Python is available on this system
     */
    public static boolean isPythonAvailable() {
        return detectVenvPython() != null || 
               commandWorks("python3") || 
               commandWorks("python");
    }
    
    /**
     * Get Python version string
     */
    public static String getPythonVersion() {
        String python = detectVenvPython();
        if (python == null) {
            python = commandWorks("python3") ? "python3" : "python";
        }
        
        try {
            ProcessBuilder pb = new ProcessBuilder(python, "--version");
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String version = reader.readLine();
                process.waitFor(5, TimeUnit.SECONDS);
                
                if (detectVenvPython() != null) {
                    return version + " (venv)";
                }
                return version;
            }
        } catch (Exception e) {
            return "Unknown";
        }
    }

    // ==================== Private Helper Methods ====================
    
    private boolean readProcessOutput(Process process, BiConsumer<Integer, String> progressCallback) 
            throws IOException {
        return readProcessOutput(process, progressCallback, null);
    }
    
    private boolean readProcessOutput(Process process, BiConsumer<Integer, String> progressCallback,
                                      java.util.function.Consumer<String> logCallback) 
            throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("   " + line);
                
                // Parse progress updates
                if (line.startsWith("PROGRESS:") && progressCallback != null) {
                    parseProgressLine(line, progressCallback);
                }
                
                // Send log to UI (filter out PROGRESS lines for cleaner display)
                if (logCallback != null && !line.startsWith("PROGRESS:") && !line.trim().isEmpty()) {
                    // Clean up and format the log line
                    String logLine = line.trim();
                    if (logLine.startsWith("Processed:")) {
                        // Skip duplicate processed lines
                        continue;
                    }
                    logCallback.accept(logLine);
                }
            }
        }
        return true;
    }
    
    private void parseProgressLine(String line, BiConsumer<Integer, String> callback) {
        try {
            String[] parts = line.substring(9).split(":");
            int percentage = Integer.parseInt(parts[0]);
            String detail = parts.length > 1 ? parts[1] : "";
            callback.accept(percentage, detail);
        } catch (Exception e) {
            // Ignore parse errors
        }
    }
    
    private String detectPythonCommand() {
        // Check environment variable override
        String envOverride = System.getenv(AppConstants.PYTHON_ENV_VAR);
        if (envOverride != null && !envOverride.isBlank()) {
            return envOverride.trim();
        }
        
        // Check virtual environment
        String venvPython = detectVenvPython();
        if (venvPython != null) {
            return venvPython;
        }
        
        // Fallback to system Python
        if (commandWorks("python3")) {
            return "python3";
        }
        if (commandWorks("python")) {
            return "python";
        }
        
        return "python3";
    }
    
    private static String detectVenvPython() {
        String userDir = System.getProperty("user.dir");
        
        // Check Unix path
        Path unixPath = Paths.get(userDir, AppConstants.VENV_DIR, AppConstants.VENV_BIN_UNIX);
        if (Files.exists(unixPath)) {
            return unixPath.toString();
        }
        
        // Check Windows path
        Path winPath = Paths.get(userDir, AppConstants.VENV_DIR, AppConstants.VENV_BIN_WINDOWS);
        if (Files.exists(winPath)) {
            return winPath.toString();
        }
        
        return null;
    }
    
    private static boolean commandWorks(String command) {
        if (command == null) {
            return false;
        }
        try {
            ProcessBuilder pb = new ProcessBuilder(command, "--version");
            Process process = pb.start();
            boolean finished = process.waitFor(5, TimeUnit.SECONDS);
            if (!finished) {
                process.destroy();
                return false;
            }
            return process.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void setCurrentProcess(Process process) {
        synchronized (processLock) {
            currentProcess = process;
        }
    }
    
    private void clearCurrentProcess() {
        synchronized (processLock) {
            currentProcess = null;
        }
    }
    
    private void logInfo(String message) {
        System.out.println("[PythonService] " + message);
    }
    
    private void logError(String message) {
        System.err.println("[PythonService] ❌ " + message);
    }
}
