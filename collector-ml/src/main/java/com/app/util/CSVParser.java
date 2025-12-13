package com.app.util;
import com.app.config.AppConstants;
import com.app.model.DataRow;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for parsing and writing CSV files.
 * Handles CSV-specific operations like escaping and column detection.
 */
public final class CSVParser {
    
    // Regex to split CSV correctly (handles quoted fields)
    private static final String CSV_SPLIT_REGEX = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";
    
    private CSVParser() {
        // Prevent instantiation
    }

    /**
     * Read CSV file and parse into list of DataRow
     */
    public static List<DataRow> readCSV(String csvPath) throws IOException {
        return readCSV(new File(csvPath));
    }

    /**
     * Read CSV file and parse into list of DataRow
     * Handles multiline fields (text with newlines inside quotes)
     */
    public static List<DataRow> readCSV(File csvFile) throws IOException {
        List<DataRow> rows = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String headerLine = br.readLine();
            
            if (headerLine == null) {
                throw new IOException("CSV file is empty");
            }
            
            // Parse header to find column indices
            ColumnIndices indices = detectColumnIndices(headerLine);
            
            // Read data rows - handle multiline fields
            String line;
            StringBuilder recordBuilder = new StringBuilder();
            
            while ((line = br.readLine()) != null) {
                recordBuilder.append(line);
                
                // Check if we have complete record (even number of quotes)
                if (isCompleteRecord(recordBuilder.toString())) {
                    DataRow row = parseLine(recordBuilder.toString(), indices);
                    if (row != null) {
                        rows.add(row);
                    }
                    recordBuilder.setLength(0); // Reset builder
                } else {
                    // Field has newline inside quotes, continue reading
                    recordBuilder.append("\n");
                }
            }
            
            // Handle last record if any
            if (recordBuilder.length() > 0) {
                DataRow row = parseLine(recordBuilder.toString(), indices);
                if (row != null) {
                    rows.add(row);
                }
            }
        }
        
        return rows;
    }
    
    /**
     * Check if CSV record is complete (balanced quotes)
     */
    private static boolean isCompleteRecord(String record) {
        int quoteCount = 0;
        boolean inQuote = false;
        
        for (int i = 0; i < record.length(); i++) {
            char c = record.charAt(i);
            if (c == '"') {
                // Check for escaped quote ("")
                if (i + 1 < record.length() && record.charAt(i + 1) == '"') {
                    i++; // Skip escaped quote
                } else {
                    inQuote = !inQuote;
                    quoteCount++;
                }
            }
        }
        
        return !inQuote; // Complete if not inside a quote
    }

    /**
     * Write list of DataRow to CSV file
     */
    public static void writeCSV(List<DataRow> rows, String csvPath) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(csvPath))) {
            // Write header
            bw.write("date,cleaned_body,keyword,sentiment,category");
            bw.newLine();
            
            // Write data rows
            for (DataRow row : rows) {
                bw.write(escapeField(row.getDate()));
                bw.write(",");
                bw.write(escapeField(row.getCleanedBody()));
                bw.write(",");
                bw.write(escapeField(row.getKeyword()));
                bw.write(",");
                bw.write(escapeField(row.getSentiment()));
                bw.write(",");
                bw.write(escapeField(row.getCategory()));
                bw.newLine();
            }
        }
    }

    /**
     * Count number of data rows in CSV (excluding header)
     */
    public static int countRows(String csvPath) throws IOException {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(csvPath))) {
            br.readLine(); // Skip header
            while (br.readLine() != null) {
                count++;
            }
        }
        return count;
    }

    /**
     * Read first N lines from a file for preview
     */
    public static List<String> readPreviewLines(String filePath, int limit) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null && lines.size() < limit) {
                lines.add(line);
            }
            // Check if there are more lines
            if (reader.readLine() != null) {
                lines.add("...");
            }
        }
        return lines;
    }

    // ==================== Private Helper Methods ====================

    private static ColumnIndices detectColumnIndices(String headerLine) {
        ColumnIndices indices = new ColumnIndices();

        String[] headers = headerLine.toLowerCase().split(",");

        for (int i = 0; i < headers.length; i++) {
            String h = headers[i].trim();

            if (h.equals("date") || h.equals("created_at")) {
                indices.dateIndex = i;
            } 
            else if (h.equals("cleaned_body") || h.equals("text")) {
                indices.cleanedBodyIndex = i;
            } 
            else if (h.equals("keyword")) {
                indices.keywordIndex = i;
            } 
            else if (h.equals("sentiment")) {
                indices.sentimentIndex = i;
            } 
            else if (h.equals("category")) {
                indices.categoryIndex = i;
            }
        }

        // ✅ xác định đây có phải output của ML không
        indices.isMlOutput =
                indices.cleanedBodyIndex != -1 &&
                indices.sentimentIndex   != -1 &&
                indices.categoryIndex    != -1;

        return indices;
    }


    private static boolean matchesAnyPattern(String header, String[] patterns) {
        for (String pattern : patterns) {
            if (header.contains(pattern)) {
                return true;
            }
        }
        return false;
    }

    private static DataRow parseLine(String line, ColumnIndices indices) {
        if (line == null || line.trim().isEmpty()) return null;

        List<String> parts = parseCSVLine(line);
        if (parts.isEmpty()) return null;
        if (indices.isMlOutput) {
            String body = getField(parts, indices.cleanedBodyIndex);
            String sent = getField(parts, indices.sentimentIndex);
            String cate = getField(parts, indices.categoryIndex);

            if (sent == null || sent.trim().isEmpty()) sent = "Neutral";
            if (cate == null || cate.trim().isEmpty()) cate = "Other";

            return new DataRow(
                null,   // date: ML output không có
                body,   // cleaned_body
                "",     // keyword: ML output không có
                sent,
                cate
            );
        }
        return DataRow.builder()
            .date(getField(parts, indices.dateIndex))
            .cleanedBody(getField(parts, indices.textIndex)) // nếu schema cũ dùng textIndex
            .keyword(getField(parts, indices.keywordIndex))
            .sentiment(getField(parts, indices.sentimentIndex))
            .category(getField(parts, indices.categoryIndex))
            .build();
    }

    
    
    /**
     * Properly parse a CSV line handling quoted fields
     */
    private static List<String> parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // Escaped quote ""
                    current.append('"');
                    i++;
                } else {
                    // Toggle quote state
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                // End of field
                result.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        
        // Add last field
        result.add(current.toString().trim());
        
        return result;
    }

    private static String getField(List<String> parts, int index) {
        if (index >= 0 && index < parts.size()) {
            String value = parts.get(index);
            return (value == null || value.isEmpty()) ? null : value;
        }
        return null;
    }
    
    private static String getField(String[] parts, int index) {
        if (index >= 0 && index < parts.length) {
            return cleanField(parts[index]);
        }
        return null;
    }

    private static String cleanField(String field) {
        if (field == null) {
            return "";
        }
        
        field = field.trim();
        
        // Remove surrounding quotes
        if (field.startsWith("\"") && field.endsWith("\"") && field.length() > 1) {
            field = field.substring(1, field.length() - 1);
        }
        
        // Unescape double quotes
        field = field.replace("\"\"", "\"");
        
        return field;
    }

    private static String escapeField(String field) {
        if (field == null) {
            return "";
        }
        
        // If contains comma, quote, or newline, wrap in quotes
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            // Escape internal quotes by doubling them
            field = field.replace("\"", "\"\"");
            return "\"" + field + "\"";
        }
        
        return field;
    }
    private static List<String> splitCSV(String line) {
        List<String> result = new ArrayList<>();
        if (line == null) return result;

        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') inQuotes = !inQuotes;
            else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim());
                current.setLength(0);
            } else current.append(c);
        }
        result.add(current.toString().trim());
        return result;
    }


    /**
     * Helper class to hold column indices
     */
    static class ColumnIndices {
        int cleanedBodyIndex=-1;
		int dateIndex = -1;
        int textIndex = -1;
        int keywordIndex = -1;
        int sentimentIndex = -1;
        int categoryIndex = -1;
        boolean isMlOutput = false;
    }
}
