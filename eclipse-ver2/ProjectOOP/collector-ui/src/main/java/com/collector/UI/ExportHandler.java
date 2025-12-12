package com.collector.UI;

import com.collector.domain.EventBus;
import com.collector.domain.EventType;
import com.app.model.DataRow;
import com.app.service.ExportService;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Handles export operations (CSV, Excel).
 * Single Responsibility: Data export to various formats.
 */
public class ExportHandler {
    
    private final Stage stage;
    
    public ExportHandler(Stage stage) {
        this.stage = stage;
    }
    
    /**
     * Export data to CSV format
     */
    public boolean exportToCSV(List<DataRow> data, File file) {
        if (data == null || data.isEmpty()) {
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "No data to export");
            return false;
        }
        
        if (file == null) {
            file = showSaveDialog("CSV files", "*.csv", "csv");
            if (file == null) return false;
        }
        
        try {
            EventBus.getInstance().publish(EventType.EXPORT_STARTED, "CSV");
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, 
                "Exporting to CSV: " + file.getName());
            
            ExportService.exportToCSV(data, file.getAbsolutePath());
            
            EventBus.getInstance().publish(EventType.EXPORT_COMPLETED, file.getAbsolutePath());
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, 
                "✅ CSV exported: " + data.size() + " records");
            
            return true;
            
        } catch (Exception e) {
            EventBus.getInstance().publish(EventType.EXPORT_FAILED, e.getMessage());
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, 
                "❌ Export failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Export data to Excel format
     */
    public boolean exportToExcel(List<DataRow> data, File file) {
        if (data == null || data.isEmpty()) {
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "❌ No data to export");
            return false;
        }
        
        if (file == null) {
            file = showSaveDialog("Excel files", "*.xlsx", "xlsx");
            if (file == null) return false;
        }
        
        try {
            EventBus.getInstance().publish(EventType.EXPORT_STARTED, "Excel");
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, 
                "Exporting to Excel: " + file.getName());
            
            ExportService.exportToExcel(data, file.getAbsolutePath(), null);
            
            EventBus.getInstance().publish(EventType.EXPORT_COMPLETED, file.getAbsolutePath());
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, 
                "Excel exported: " + data.size() + " records");
            
            return true;
            
        } catch (Exception e) {
            EventBus.getInstance().publish(EventType.EXPORT_FAILED, e.getMessage());
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, 
                "❌ Export failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Show export dialog and export to selected format
     */
    public boolean exportWithDialog(List<DataRow> data) {
        if (data == null || data.isEmpty()) {
            EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "❌ No data to export");
            return false;
        }
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Data");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Excel files", "*.xlsx"),
            new FileChooser.ExtensionFilter("CSV files", "*.csv")
        );
        fileChooser.setInitialFileName("analysis_results");
        
        File file = fileChooser.showSaveDialog(stage);
        if (file == null) return false;
        
        String fileName = file.getName().toLowerCase();
        if (fileName.endsWith(".xlsx")) {
            return exportToExcel(data, file);
        } else if (fileName.endsWith(".csv")) {
            return exportToCSV(data, file);
        } else {
            // Default to Excel
            File excelFile = new File(file.getAbsolutePath() + ".xlsx");
            return exportToExcel(data, excelFile);
        }
    }
    
    /**
     * Show save file dialog
     */
    private File showSaveDialog(String description, String extension, String defaultExt) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save " + description);
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(description, extension)
        );
        fileChooser.setInitialFileName("analysis_results." + defaultExt);
        
        return fileChooser.showSaveDialog(stage);
    }
}
