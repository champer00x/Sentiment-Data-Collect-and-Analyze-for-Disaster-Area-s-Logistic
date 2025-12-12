package com.collector.domain;

import java.nio.file.Path;
import java.time.LocalDate;

public class CollectRequest {

    private SourceType source;
    private String apiKey;
    private String keyword;
    private LocalDate startDate;
    private LocalDate endDate;
    private Path outputPath;

    public CollectRequest(SourceType source,
                          String apiKey,
                          String keyword,
                          LocalDate startDate,
                          LocalDate endDate,
                          Path outputPath) {
        this.source = source;
        this.apiKey = apiKey;
        this.keyword = keyword;
        this.startDate = startDate;
        this.endDate = endDate;
        this.outputPath = outputPath;
    }

    public SourceType getSource() {
        return source;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getKeyword() {
        return keyword;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Path getOutputPath() {
        return outputPath;
    }
}