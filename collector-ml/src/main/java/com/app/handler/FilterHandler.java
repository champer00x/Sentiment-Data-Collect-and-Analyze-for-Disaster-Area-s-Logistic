package com.app.handler;

import com.collector.domain.EventBus;
import com.collector.domain.EventType;
import com.collector.domain.FilterCriteria;
import com.app.model.DataRow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FilterHandler {

    private List<DataRow> allData = new ArrayList<DataRow>();
    private List<DataRow> filteredData = new ArrayList<DataRow>();

    public void setData(List<DataRow> data) {
        this.allData = new ArrayList<DataRow>(data);
        this.filteredData = new ArrayList<DataRow>(data);
    }

    public List<DataRow> getAllData() {
        return allData;
    }

    public List<DataRow> getFilteredData() {
        return filteredData;
    }

    public List<DataRow> filterByDateRange(LocalDate startDate, LocalDate endDate) {
        filteredData = allData.stream()
            .filter(row -> {
                LocalDate rowDate = row.getParsedDate();
                if (rowDate == null) return false;
                if (startDate != null && rowDate.isBefore(startDate)) return false;
                if (endDate != null && rowDate.isAfter(endDate)) return false;
                return true;
            })
            .collect(Collectors.toList());

        EventBus.getInstance().publish(EventType.FILTER_APPLIED,
            new FilterCriteria(startDate, endDate, null));

        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE,
            "🔍 Filtered: " + filteredData.size() + "/" + allData.size() + " records");

        return filteredData;
    }

    public List<DataRow> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            filteredData = new ArrayList<DataRow>(allData);
            EventBus.getInstance().publish(EventType.FILTER_RESET, null);
            return filteredData;
        }

        String lowerQuery = query.toLowerCase().trim();

        filteredData = allData.stream()
            .filter(row -> matchesQuery(row, lowerQuery))
            .collect(Collectors.toList());

        EventBus.getInstance().publish(EventType.SEARCH_PERFORMED, query);

        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE,
            "🔎 Search \"" + query + "\": " + filteredData.size() + " results");

        return filteredData;
    }

    public List<DataRow> resetFilters() {
        filteredData = new ArrayList<DataRow>(allData);
        EventBus.getInstance().publish(EventType.FILTER_RESET, null);
        EventBus.getInstance().publish(EventType.UI_LOG_MESSAGE, "🔄 Filters reset");
        return filteredData;
    }

    private boolean matchesQuery(DataRow row, String lowerQuery) {
        String text = row.getCleanedBody();
        String keyword = row.getKeyword();
        String category = row.getCategory();
        String sentiment = row.getSentiment();

        return (text != null && text.toLowerCase().contains(lowerQuery)) ||
               (keyword != null && keyword.toLowerCase().contains(lowerQuery)) ||
               (category != null && category.toLowerCase().contains(lowerQuery)) ||
               (sentiment != null && sentiment.toLowerCase().contains(lowerQuery));
       
    }
    public FilterStats getFilterStats() {
        return new FilterStats(allData.size(), filteredData.size());
    }

    public static class FilterStats {
        public final int totalCount;
        public final int filteredCount;

        public FilterStats(int totalCount, int filteredCount) {
            this.totalCount = totalCount;
            this.filteredCount = filteredCount;
        }

        public String getDisplayText() {
            if (totalCount == filteredCount) {
                return "Showing all " + totalCount + " records";
            }
            return "Showing " + filteredCount + " of " + totalCount + " records";
        }
    }


	
}
