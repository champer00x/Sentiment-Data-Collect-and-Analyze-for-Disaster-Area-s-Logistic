package com.app.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Model class representing the complete analysis result.
 * Contains all data rows and computed statistics.
 */
public class AnalysisResult {
    private final List<DataRow> rows;
    private final Statistics statistics;

    public AnalysisResult(List<DataRow> rows) {
        this.rows = Collections.unmodifiableList(rows);
        this.statistics = new Statistics(rows);
    }

    public List<DataRow> getRows() {
        return rows;
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public int getTotalCount() {
        return rows.size();
    }

    public boolean isEmpty() {
        return rows.isEmpty();
    }

    /**
     * Inner class containing computed statistics
     */
    public static class Statistics {
        private final int total;
        private final int positiveCount;
        private final int neutralCount;
        private final int negativeCount;
        private final Map<String, Long> sentimentDistribution;
        private final Map<String, Long> categoryDistribution;

        public Statistics(List<DataRow> rows) {
            this.total = rows.size();
            this.sentimentDistribution = rows.stream()
                .filter(row -> row.getSentiment() != null && !row.getSentiment().isEmpty())
                .collect(Collectors.groupingBy(DataRow::getSentiment, Collectors.counting()));
            
            this.positiveCount = sentimentDistribution.getOrDefault("Positive", 0L).intValue();
            this.neutralCount = sentimentDistribution.getOrDefault("Neutral", 0L).intValue();
            this.negativeCount = sentimentDistribution.getOrDefault("Negative", 0L).intValue();

            this.categoryDistribution = rows.stream()
                .filter(row -> row.getCategory() != null && !row.getCategory().isEmpty())
                .collect(Collectors.groupingBy(DataRow::getCategory, Collectors.counting()));
        }

        public int getTotal() {
            return total;
        }

        public int getPositiveCount() {
            return positiveCount;
        }

        public int getNeutralCount() {
            return neutralCount;
        }

        public int getNegativeCount() {
            return negativeCount;
        }

        public Map<String, Long> getSentimentDistribution() {
            return Collections.unmodifiableMap(sentimentDistribution);
        }

        public Map<String, Long> getCategoryDistribution() {
            return Collections.unmodifiableMap(categoryDistribution);
        }

        public double getPositivePercentage() {
            return total > 0 ? (positiveCount * 100.0 / total) : 0;
        }

        public double getNeutralPercentage() {
            return total > 0 ? (neutralCount * 100.0 / total) : 0;
        }

        public double getNegativePercentage() {
            return total > 0 ? (negativeCount * 100.0 / total) : 0;
        }
    }
}
