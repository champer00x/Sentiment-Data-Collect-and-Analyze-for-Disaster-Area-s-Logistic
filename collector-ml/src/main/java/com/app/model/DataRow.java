package com.app.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Model class representing a single row of analyzed data.
 * Immutable data object for better thread safety.
 */
public class DataRow {
    private final String date;
    private final String cleanedBody;
    private final String keyword;
    private final String sentiment;
    private final String category;

    /**
     * Default constructor for CSV parsing
     */
    public DataRow() {
        this(null, null, null, null, null);
    }

    /**
     * Full constructor
     */
    public DataRow(String date, String cleanedBody, String keyword, String sentiment, String category) {
        this.date = date;
        this.cleanedBody = cleanedBody;
        this.keyword = keyword;
        this.sentiment = sentiment;
        this.category = category;
    }

    // Builder pattern for mutable construction during parsing
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String date;
        private String cleanedBody;
        private String keyword;
        private String sentiment;
        private String category;

        public Builder date(String date) {
            this.date = date;
            return this;
        }

        public Builder cleanedBody(String cleanedBody) {
            this.cleanedBody = cleanedBody;
            return this;
        }

        public Builder keyword(String keyword) {
            this.keyword = keyword;
            return this;
        }

        public Builder sentiment(String sentiment) {
            this.sentiment = sentiment;
            return this;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public DataRow build() {
            return new DataRow(date, cleanedBody, keyword, sentiment, category);
        }
    }

    // Getters
    public String getDate() {
        return date;
    }

    public String getCleanedBody() {
        return cleanedBody;
    }

    public String getKeyword() {
        return keyword;
    }

    public String getSentiment() {
        return sentiment != null ? sentiment : "";
    }

    public String getCategory() {
        return category != null ? category : "";
    }

    /**
     * Parse date string to LocalDate for filtering
     * Supports multiple date formats including ISO 8601 timestamps
     */
    public LocalDate getParsedDate() {
        if (date == null || date.isEmpty()) {
            return null;
        }
        
        String dateStr = date.trim();
        
        // Handle ISO 8601 format with time (e.g., "2024-09-27T11:29:03Z")
        if (dateStr.contains("T")) {
            try {
                // Extract just the date part before 'T'
                String datePart = dateStr.split("T")[0];
                return LocalDate.parse(datePart);
            } catch (Exception ignored) {
            }
        }
        
        // Try standard ISO date format first
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            // Try common date formats
            String[] formats = {"yyyy-MM-dd", "dd/MM/yyyy", "MM/dd/yyyy", "yyyy/MM/dd", "dd-MM-yyyy"};
            for (String format : formats) {
                try {
                    return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(format));
                } catch (DateTimeParseException ignored) {
                }
            }
            return null;
        }
    }
    
    /**
     * Get formatted date string for display (user-friendly format with time if available)
     */
    public String getFormattedDate() {
        if (date == null || date.isEmpty()) {
            return date;
        }
        
        String dateStr = date.trim();
        
        // Handle ISO 8601 format with time (e.g., "2024-09-27T11:29:03Z")
        if (dateStr.contains("T")) {
            try {
                // Try parsing as ZonedDateTime first (with Z suffix)
                if (dateStr.endsWith("Z")) {
                    ZonedDateTime zdt = ZonedDateTime.parse(dateStr);
                    return zdt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                }
                // Try as LocalDateTime
                LocalDateTime ldt = LocalDateTime.parse(dateStr.split("Z")[0]);
                return ldt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            } catch (Exception e) {
                // Fall through to date-only parsing
            }
        }
        
        // Fall back to date-only format
        LocalDate parsed = getParsedDate();
        if (parsed != null) {
            return parsed.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        return date; // Return original if can't parse
    }

    /**
     * Check if this row has valid text content
     */
    public boolean hasValidText() {
        return cleanedBody != null && !cleanedBody.trim().isEmpty();
    }

    /**
     * Check if this row has a valid date
     */
    public boolean hasValidDate() {
        return getParsedDate() != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataRow dataRow = (DataRow) o;
        return Objects.equals(date, dataRow.date) &&
               Objects.equals(cleanedBody, dataRow.cleanedBody) &&
               Objects.equals(keyword, dataRow.keyword) &&
               Objects.equals(sentiment, dataRow.sentiment) &&
               Objects.equals(category, dataRow.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, cleanedBody, keyword, sentiment, category);
    }

    @Override
    public String toString() {
        return "DataRow{" +
               "date='" + date + '\'' +
               ", cleanedBody='" + (cleanedBody != null ? cleanedBody.substring(0, Math.min(50, cleanedBody.length())) + "..." : "null") + '\'' +
               ", keyword='" + keyword + '\'' +
               ", sentiment='" + sentiment + '\'' +
               ", category='" + category + '\'' +
               '}';
    }
    
}
