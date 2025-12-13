
package com.collector.domain;

import java.time.LocalDate;

public class RequestValidator {

    public void validate(CollectRequest request) {
        if (request.getApiKey() == null || request.getApiKey().trim().isEmpty()) {
            throw new IllegalArgumentException("API key is required");
        }
        if (request.getKeyword() == null || request.getKeyword().trim().isEmpty()) {
            throw new IllegalArgumentException("Keyword is required");
        }
        LocalDate start = request.getStartDate();
        LocalDate end = request.getEndDate();
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end date are required");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must be after or equal to start date");
        }
        if (request.getOutputPath() == null) {
            throw new IllegalArgumentException("Output path is required");
        }
    }
}
