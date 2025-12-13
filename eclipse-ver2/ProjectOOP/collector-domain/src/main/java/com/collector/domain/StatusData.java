package com.collector.domain;

public class StatusData {
    public final String status;
    public final boolean error;

    public StatusData(String status, boolean error) {
        this.status = status;
        this.error = error;
    }
}
