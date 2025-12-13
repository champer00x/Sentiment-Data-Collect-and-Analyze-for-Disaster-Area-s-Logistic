package com.collector.UI;

import com.app.config.AppConstants;
import com.app.model.DataRow;
import javafx.scene.chart.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages chart creation and updates for the analysis results.
 * Supports 6 chart types:
 * 1. Sentiment Overview (Pie) - Sentiment distribution pie chart
 * 2. Sentiment Distribution (Bar) - Sentiment bar chart
 * 3. Category Mentions (Bar) - Category frequency bar chart
 * 4. Category Distribution (Pie) - Category pie chart
 * 5. Sentiment Over Time (Line) - Sentiment trend line chart
 * 6. Category Over Time (Line) - Category trend line chart
 */
public class ChartManager {
    
    // Time grouping options for line charts
    public static final String TIME_GROUP_DAY = "By Day";
    public static final String TIME_GROUP_WEEK = "By Week";
    public static final String TIME_GROUP_MONTH = "By Month";
    
    private static final String[] TIME_GROUP_OPTIONS = {
        TIME_GROUP_DAY, TIME_GROUP_WEEK, TIME_GROUP_MONTH
    };
    
    // Chart color schemes
    private static final String POSITIVE_COLOR = "#27ae60";
    private static final String NEUTRAL_COLOR = "#f39c12";
    private static final String NEGATIVE_COLOR = "#e74c3c";
    
    private static final String[] CATEGORY_COLORS = {
        "#3498db", "#9b59b6", "#1abc9c", "#e67e22", "#2ecc71",
        "#e74c3c", "#f1c40f", "#34495e", "#16a085", "#8e44ad"
    };
    
    private final PieChart sentimentPieChart;
    private final PieChart categoryPieChart;
    private final BarChart<String, Number> categoryBarChart;
    private final BarChart<String, Number> sentimentBarChart;
    private final LineChart<String, Number> sentimentTimeChart;
    private final LineChart<String, Number> categoryTimeChart;
    
    private List<DataRow> currentData;
    private String currentTimeGroup = TIME_GROUP_DAY;
    
    public ChartManager(PieChart sentimentPieChart,
                        BarChart<String, Number> sentimentBarChart,
                        BarChart<String, Number> categoryBarChart,
                        PieChart categoryPieChart,
                        LineChart<String, Number> sentimentTimeChart,
                        LineChart<String, Number> categoryTimeChart) {
        this.sentimentPieChart = sentimentPieChart;
        this.sentimentBarChart = sentimentBarChart;
        this.categoryBarChart = categoryBarChart;
        this.categoryPieChart = categoryPieChart;
        this.sentimentTimeChart = sentimentTimeChart;
        this.categoryTimeChart = categoryTimeChart;
    }
    
    /**
     * Get available time grouping options
     */
    public static String[] getTimeGroupOptions() {
        return TIME_GROUP_OPTIONS;
    }
    
    /**
     * Set time grouping and refresh line charts
     */
    public void setTimeGroup(String timeGroup) {
        this.currentTimeGroup = timeGroup;
        if (currentData != null && !currentData.isEmpty()) {
            updateSentimentTimeChart(currentData);
            updateCategoryTimeChart(currentData);
        }
    }
    
    /**
     * Get period string based on time grouping setting
     */
    private String getTimePeriod(LocalDate date) {
        if (date == null) return "Unknown";
        
        switch (currentTimeGroup) {
        case TIME_GROUP_WEEK:
            int weekNum = date.get(WeekFields.ISO.weekOfWeekBasedYear());
            return String.format("W%d-%02d", date.getYear(), weekNum);

        case TIME_GROUP_MONTH:
            return date.format(DateTimeFormatter.ofPattern("yyyy-MM"));

        default:
            return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
    }


    /**
     * Update all charts with new data
     */
    public void updateAllCharts(List<DataRow> results) {
        this.currentData = results;
        updateSentimentPieChart(results);
        updateSentimentBarChart(results);
        updateCategoryBarChart(results);
        updateCategoryPieChart(results);
        updateSentimentTimeChart(results);
        updateCategoryTimeChart(results);
    }

    /**
     * Show only the selected chart type
     */
    public void showChartType(String chartType) {
        hideAllCharts();
        
        switch (chartType) {
        case AppConstants.CHART_PIE:
            showChart(sentimentPieChart);
            break;

        case AppConstants.CHART_SENTIMENT_BAR:
            showChart(sentimentBarChart);
            break;

        case AppConstants.CHART_CATEGORY_BAR:
            showChart(categoryBarChart);
            break;

        case AppConstants.CHART_CATEGORY_PIE:
            showChart(categoryPieChart);
            break;

        case AppConstants.CHART_SENTIMENT_TIME:
            showChart(sentimentTimeChart);
            break;

        case AppConstants.CHART_CATEGORY_TIME:
            showChart(categoryTimeChart);
            break;

        default:
            showChart(sentimentPieChart);
            break;
    }

    }

    /**
     * Get available chart types
     */
    public static String[] getChartTypes() {
        return AppConstants.CHART_TYPES;
    }

    // ==================== Pie Chart: Sentiment Overview ====================

    private void updateSentimentPieChart(List<DataRow> results) {
        Map<String, Long> counts = results.stream()
            .filter(row -> row.getSentiment() != null && !row.getSentiment().isEmpty())
            .collect(Collectors.groupingBy(DataRow::getSentiment, Collectors.counting()));
        
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        
        sentimentPieChart.getData().clear();
        
        // Add data in specific order: Positive, Neutral, Negative
        addPieData(counts, "Positive", total, POSITIVE_COLOR);
        addPieData(counts, "Neutral", total, NEUTRAL_COLOR);
        addPieData(counts, "Negative", total, NEGATIVE_COLOR);
        
        // Style the pie chart
        sentimentPieChart.setLegendVisible(true);
        sentimentPieChart.setLabelsVisible(true);
    }
    
    private void addPieData(Map<String, Long> counts, String sentiment, long total, String color) {
        Long count = counts.get(sentiment);
        if (count != null && count > 0) {
            double percentage = (count * 100.0) / total;
            String label = String.format("%s: %d (%.1f%%)", sentiment, count, percentage);
            PieChart.Data data = new PieChart.Data(label, count);
            sentimentPieChart.getData().add(data);
            
            // Apply color after adding to chart
            data.getNode().setStyle("-fx-pie-color: " + color + ";");
        }
    }

    // ==================== Bar Chart: Category Mentions ====================
    
    // Valid categories list (only display these categories)
    private static final Set<String> VALID_CATEGORIES;

    static {
        Set<String> s = new HashSet<>();
        s.add("housing");
        s.add("transportation");
        s.add("food");
        s.add("medical");
        s.add("cash");
        s.add("clothing");
        s.add("water");
        s.add("education");
        s.add("sanitation");
        s.add("energy");
        s.add("communication");
        s.add("protection");
        s.add("psychosocial");
        s.add("shelter_nfi");
        VALID_CATEGORIES = Collections.unmodifiableSet(s);
    }


    private void updateCategoryBarChart(List<DataRow> results) {
        if (categoryBarChart == null) return;
        
        // Count mentions of each category
        // If a row has "housing, food" then housing +1, food +1
        Map<String, Long> counts = getCategoryCounts(results);
        
        // Sort by count descending
        List<Map.Entry<String, Long>> sortedEntries = counts.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .collect(Collectors.toList());
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Mentions");
        
        for (Map.Entry<String, Long> entry : sortedEntries) {
            XYChart.Data<String, Number> data = new XYChart.Data<>(entry.getKey(), entry.getValue());
            series.getData().add(data);
        }
        
        categoryBarChart.getData().clear();
        categoryBarChart.getData().add(series);
        
        // Apply colors to bars after adding to chart
        int colorIndex = 0;
        for (XYChart.Data<String, Number> data : series.getData()) {
            final int idx = colorIndex;
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-bar-fill: " + CATEGORY_COLORS[idx % CATEGORY_COLORS.length] + ";");
                }
            });
            colorIndex++;
        }
        
        // Update axis label
        categoryBarChart.setLegendVisible(false);
    }

    // ==================== Line Chart: Sentiment Over Time ====================

    private void updateSentimentTimeChart(List<DataRow> results) {
        if (sentimentTimeChart == null) {
            System.out.println("⚠️ sentimentTimeChart is null!");
            return;
        }
        
        List<DataRow> withDates = results.stream()
            .filter(DataRow::hasValidDate)
            .collect(Collectors.toList());
        
        sentimentTimeChart.getData().clear();
        
        if (withDates.isEmpty()) {
            System.out.println("⚠️ No valid dates found for time chart");
            return;
        }
        
        System.out.println("📊 Creating time chart with " + withDates.size() + " records, grouped by: " + currentTimeGroup);
        
        // Group by time period
        Map<String, Map<String, Long>> sentByPeriod = new TreeMap<>();
        
        for (DataRow row : withDates) {
            String period = getTimePeriod(row.getParsedDate());
            String sentiment = row.getSentiment();
            
            sentByPeriod.computeIfAbsent(period, k -> new HashMap<>());
            sentByPeriod.get(period).merge(sentiment, 1L, Long::sum);
        }
        
        System.out.println("📅 Found " + sentByPeriod.size() + " unique periods");
        
        // Create series for each sentiment type
        XYChart.Series<String, Number> positiveSeries = new XYChart.Series<>();
        positiveSeries.setName("Positive");
        
        XYChart.Series<String, Number> neutralSeries = new XYChart.Series<>();
        neutralSeries.setName("Neutral");
        
        XYChart.Series<String, Number> negativeSeries = new XYChart.Series<>();
        negativeSeries.setName("Negative");
        
        // Populate series with data
        for (Map.Entry<String, Map<String, Long>> entry : sentByPeriod.entrySet()) {
            String period = entry.getKey();
            Map<String, Long> sentiments = entry.getValue();
            
            positiveSeries.getData().add(new XYChart.Data<>(period, sentiments.getOrDefault("Positive", 0L)));
            neutralSeries.getData().add(new XYChart.Data<>(period, sentiments.getOrDefault("Neutral", 0L)));
            negativeSeries.getData().add(new XYChart.Data<>(period, sentiments.getOrDefault("Negative", 0L)));
        }
        
        // Add series in order
        sentimentTimeChart.getData().addAll(positiveSeries, neutralSeries, negativeSeries);
        
        // Apply colors to lines
        applyLineColor(positiveSeries, POSITIVE_COLOR);
        applyLineColor(neutralSeries, NEUTRAL_COLOR);
        applyLineColor(negativeSeries, NEGATIVE_COLOR);
        
        sentimentTimeChart.setLegendVisible(true);
        sentimentTimeChart.setCreateSymbols(true);
    }
    
    private void applyLineColor(XYChart.Series<String, Number> series, String color) {
        series.nodeProperty().addListener((obs, oldNode, newNode) -> {
            if (newNode != null) {
                newNode.lookup(".chart-series-line").setStyle("-fx-stroke: " + color + "; -fx-stroke-width: 2px;");
            }
        });
        
        for (XYChart.Data<String, Number> data : series.getData()) {
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-background-color: " + color + ", white;");
                }
            });
        }
    }

    // ==================== Bar Chart: Sentiment Distribution ====================

    private void updateSentimentBarChart(List<DataRow> results) {
        if (sentimentBarChart == null) return;
        
        Map<String, Long> sentCounts = results.stream()
            .collect(Collectors.groupingBy(DataRow::getSentiment, Collectors.counting()));
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Sentiment");
        
        // Add in consistent order
        String[] sentiments = {"Positive", "Neutral", "Negative"};
        String[] colors = {POSITIVE_COLOR, NEUTRAL_COLOR, NEGATIVE_COLOR};
        
        for (int i = 0; i < sentiments.length; i++) {
            String sent = sentiments[i];
            Long count = sentCounts.getOrDefault(sent, 0L);
            XYChart.Data<String, Number> data = new XYChart.Data<>(sent, count);
            series.getData().add(data);
            
            final String color = colors[i];
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-bar-fill: " + color + ";");
                }
            });
        }
        
        sentimentBarChart.getData().clear();
        sentimentBarChart.getData().add(series);
        sentimentBarChart.setLegendVisible(false);
    }

    // ==================== Pie Chart: Category Distribution ====================

    private void updateCategoryPieChart(List<DataRow> results) {
        if (categoryPieChart == null) return;
        
        Map<String, Long> counts = getCategoryCounts(results);
        categoryPieChart.getData().clear();
        
        int colorIndex = 0;
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            PieChart.Data data = new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue());
            categoryPieChart.getData().add(data);
            
            final String color = CATEGORY_COLORS[colorIndex % CATEGORY_COLORS.length];
            data.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-pie-color: " + color + ";");
                }
            });
            colorIndex++;
        }
        
        categoryPieChart.setLegendVisible(true);
    }

    // ==================== Line Chart: Category Over Time ====================

    private void updateCategoryTimeChart(List<DataRow> results) {
        if (categoryTimeChart == null) return;
        
        List<DataRow> withDates = results.stream()
            .filter(DataRow::hasValidDate)
            .collect(Collectors.toList());
        
        categoryTimeChart.getData().clear();
        
        if (withDates.isEmpty()) {
            System.out.println("⚠️ No valid dates found for category time chart");
            return;
        }
        
        // Get all unique individual categories (split multi-categories)
        Set<String> categories = getAllCategories(results);
        
        // Group by time period, then count each individual category
        Map<String, Map<String, Long>> catByPeriod = new TreeMap<>();
        
        for (DataRow row : withDates) {
            String period = getTimePeriod(row.getParsedDate());
            String category = row.getCategory();
            if (category == null || category.trim().isEmpty()) continue;
            
            catByPeriod.computeIfAbsent(period, k -> new HashMap<>());
            
            // Split categories and count each one
            String[] parts = category.split("[,;]|\\s+and\\s+");
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    catByPeriod.get(period).merge(trimmed, 1L, Long::sum);
                }
            }
        }
        
        // Create a series for each category
        int colorIndex = 0;
        for (String category : categories) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(category);
            
            for (Map.Entry<String, Map<String, Long>> periodEntry : catByPeriod.entrySet()) {
                String period = periodEntry.getKey();
                Long count = periodEntry.getValue().getOrDefault(category, 0L);
                series.getData().add(new XYChart.Data<>(period, count));
            }
            
            categoryTimeChart.getData().add(series);
            
            final String color = CATEGORY_COLORS[colorIndex % CATEGORY_COLORS.length];
            applyLineColor(series, color);
            colorIndex++;
        }
        
        categoryTimeChart.setLegendVisible(true);
        categoryTimeChart.setCreateSymbols(true);
    }

    // ==================== Helper Methods ====================

    /**
     * Count categories, splitting multi-category entries.
     * E.g., "Tech, Finance" counts as +1 for "Tech" and +1 for "Finance"
     */
    private Map<String, Long> getCategoryCounts(List<DataRow> results) {
        Map<String, Long> counts = new HashMap<>();
        
        for (DataRow row : results) {
            String category = row.getCategory();
            if (category == null || category.trim().isEmpty()) continue;
            
            // Split by comma, semicolon, or " and "
            String[] parts = category.split("[,;]|\\s+and\\s+");
            
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    counts.merge(trimmed, 1L, Long::sum);
                }
            }
        }
        
        return counts;
    }
    
    /**
     * Get all unique individual categories from results
     */
    private Set<String> getAllCategories(List<DataRow> results) {
        Set<String> categories = new HashSet<>();
        
        for (DataRow row : results) {
            String category = row.getCategory();
            if (category == null || category.trim().isEmpty()) continue;
            
            String[] parts = category.split("[,;]|\\s+and\\s+");
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    categories.add(trimmed);
                }
            }
        }
        
        return categories;
    }

    // ==================== Visibility Helpers ====================

    private void hideAllCharts() {
        hideChart(sentimentPieChart);
        hideChart(sentimentBarChart);
        hideChart(categoryBarChart);
        hideChart(categoryPieChart);
        hideChart(sentimentTimeChart);
        hideChart(categoryTimeChart);
    }
    
    private void hideChart(javafx.scene.Node chart) {
        if (chart != null) {
            chart.setVisible(false);
            chart.setManaged(false);
        }
    }
    
    private void showChart(javafx.scene.Node chart) {
        if (chart != null) {
            chart.setVisible(true);
            chart.setManaged(true);
        }
    }
}
