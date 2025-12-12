package com.collector.domain;

import java.time.LocalDate;

public class FilterCriteria {
    public final LocalDate startDate;
    public final LocalDate endDate;
    public final String query;

    public FilterCriteria(LocalDate startDate, LocalDate endDate, String query) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.query = query;
    }
}
