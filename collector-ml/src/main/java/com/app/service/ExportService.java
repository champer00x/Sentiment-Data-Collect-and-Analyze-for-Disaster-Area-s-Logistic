package com.app.service;

import com.app.model.AnalysisResult;
import com.app.model.DataRow;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.List;

/**
 * Service for exporting analysis results to various file formats.
 * Supports CSV and Excel (XLSX) formats.
 */
public class ExportService {
    
    // Excel column headers
    private static final String[] HEADERS = {"Date", "Text", "Keyword", "Sentiment", "Category"};
    
    /**
     * Export data to CSV file
     */
    public static void exportToCSV(List<DataRow> data, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write header
            writer.write(String.join(",", HEADERS));
            writer.newLine();
            
            // Write data rows
            for (DataRow row : data) {
                writer.write(escapeCSV(row.getDate()));
                writer.write(",");
                writer.write(escapeCSV(row.getCleanedBody()));
                writer.write(",");
                writer.write(escapeCSV(row.getKeyword()));
                writer.write(",");
                writer.write(escapeCSV(row.getSentiment()));
                writer.write(",");
                writer.write(escapeCSV(row.getCategory()));
                writer.newLine();
            }
        }
    }
    
    /**
     * Export data to Excel file (XLSX format) - basic version
     */
    public static void exportToExcel(List<DataRow> data, String filePath) throws IOException {
        exportToExcel(data, filePath, null);
    }
    
    /**
     * Export data to Excel file with optional statistics
     */
    public static void exportToExcel(List<DataRow> data, String filePath, 
            AnalysisResult.Statistics stats) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            
            // Create summary sheet if stats provided
            if (stats != null) {
                Sheet summarySheet = workbook.createSheet("Summary");
                createSummarySheet(workbook, summarySheet, stats.getTotal(),
                    stats.getPositiveCount(), stats.getNeutralCount(), stats.getNegativeCount());
            }
            
            // Create data sheet
            Sheet sheet = workbook.createSheet("Analysis Results");
            
            // Create header style
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // Create sentiment styles
            CellStyle positiveStyle = createSentimentStyle(workbook, IndexedColors.LIGHT_GREEN);
            CellStyle neutralStyle = createSentimentStyle(workbook, IndexedColors.LIGHT_YELLOW);
            CellStyle negativeStyle = createSentimentStyle(workbook, IndexedColors.ROSE);
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Create data rows
            int rowNum = 1;
            for (DataRow dataRow : data) {
                Row row = sheet.createRow(rowNum++);
                
                createCell(row, 0, dataRow.getDate(), null);
                createCell(row, 1, dataRow.getCleanedBody(), null);
                createCell(row, 2, dataRow.getKeyword(), null);
                
                // Apply color to sentiment cell
                CellStyle sentimentStyle = getSentimentStyle(dataRow.getSentiment(), 
                    positiveStyle, neutralStyle, negativeStyle);
                createCell(row, 3, dataRow.getSentiment(), sentimentStyle);
                
                createCell(row, 4, dataRow.getCategory(), null);
            }
            
            // Auto-size columns
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
                // Set minimum width for text column
                if (i == 1) {
                    sheet.setColumnWidth(i, Math.min(sheet.getColumnWidth(i), 15000));
                }
            }
            
            // Freeze header row
            sheet.createFreezePane(0, 1);
            
            // Enable filter
            sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(
                0, data.size(), 0, HEADERS.length - 1));
            
            // Write to file
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }
    
    /**
     * Export data to Excel with statistics sheet
     */
    public static void exportToExcelWithStats(List<DataRow> data, String filePath, 
            int positiveCount, int neutralCount, int negativeCount) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            
            // Sheet 1: Summary Statistics
            Sheet summarySheet = workbook.createSheet("Summary");
            createSummarySheet(workbook, summarySheet, data.size(), 
                positiveCount, neutralCount, negativeCount);
            
            // Sheet 2: All Data
            Sheet dataSheet = workbook.createSheet("Analysis Results");
            createDataSheet(workbook, dataSheet, data);
            
            // Write to file
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }
    
    // ==================== Private Helper Methods ====================
    
    private static void createSummarySheet(Workbook workbook, Sheet sheet, 
            int total, int positive, int neutral, int negative) {
        
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);
        
        CellStyle labelStyle = workbook.createCellStyle();
        Font labelFont = workbook.createFont();
        labelFont.setBold(true);
        labelStyle.setFont(labelFont);
        
        // Title
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Sentiment Analysis Summary");
        titleCell.setCellStyle(titleStyle);
        
        // Statistics
        int rowNum = 2;
        createStatRow(sheet, rowNum++, "Total Records", total, labelStyle);
        createStatRow(sheet, rowNum++, "Positive", positive, labelStyle);
        createStatRow(sheet, rowNum++, "Neutral", neutral, labelStyle);
        createStatRow(sheet, rowNum++, "Negative", negative, labelStyle);
        
        // Percentages
        rowNum++;
        if (total > 0) {
            createStatRow(sheet, rowNum++, "Positive %", 
                String.format("%.1f%%", positive * 100.0 / total), labelStyle);
            createStatRow(sheet, rowNum++, "Neutral %", 
                String.format("%.1f%%", neutral * 100.0 / total), labelStyle);
            createStatRow(sheet, rowNum++, "Negative %", 
                String.format("%.1f%%", negative * 100.0 / total), labelStyle);
        }
        
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }
    
    private static void createStatRow(Sheet sheet, int rowNum, String label, Object value, CellStyle labelStyle) {
        Row row = sheet.createRow(rowNum);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(labelStyle);
        
        Cell valueCell = row.createCell(1);
        if (value instanceof Integer) {
            valueCell.setCellValue((Integer) value);
        } else {
            valueCell.setCellValue(value.toString());
        }
    }
    
    private static void createDataSheet(Workbook workbook, Sheet sheet, List<DataRow> data) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle positiveStyle = createSentimentStyle(workbook, IndexedColors.LIGHT_GREEN);
        CellStyle neutralStyle = createSentimentStyle(workbook, IndexedColors.LIGHT_YELLOW);
        CellStyle negativeStyle = createSentimentStyle(workbook, IndexedColors.ROSE);
        
        // Header row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // Data rows
        int rowNum = 1;
        for (DataRow dataRow : data) {
            Row row = sheet.createRow(rowNum++);
            
            createCell(row, 0, dataRow.getDate(), null);
            createCell(row, 1, dataRow.getCleanedBody(), null);
            createCell(row, 2, dataRow.getKeyword(), null);
            
            CellStyle sentimentStyle = getSentimentStyle(dataRow.getSentiment(),
                positiveStyle, neutralStyle, negativeStyle);
            createCell(row, 3, dataRow.getSentiment(), sentimentStyle);
            
            createCell(row, 4, dataRow.getCategory(), null);
        }
        
        // Auto-size and format
        for (int i = 0; i < HEADERS.length; i++) {
            sheet.autoSizeColumn(i);
            if (i == 1) {
                sheet.setColumnWidth(i, Math.min(sheet.getColumnWidth(i), 15000));
            }
        }
        
        sheet.createFreezePane(0, 1);
        if (!data.isEmpty()) {
            sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(
                0, data.size(), 0, HEADERS.length - 1));
        }
    }
    
    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
    
    private static CellStyle createSentimentStyle(Workbook workbook, IndexedColors color) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
    
    private static CellStyle getSentimentStyle(String sentiment, 
            CellStyle positive, CellStyle neutral, CellStyle negative) {
        if (sentiment == null) return null;
        return switch (sentiment.toLowerCase()) {
            case "positive" -> positive;
            case "neutral" -> neutral;
            case "negative" -> negative;
            default -> null;
        };
    }
    
    private static void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value != null ? value : "");
        if (style != null) {
            cell.setCellStyle(style);
        }
    }
    
    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
