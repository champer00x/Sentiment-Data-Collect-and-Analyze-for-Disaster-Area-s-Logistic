package com.collector.domain;

import java.util.List;

public class CommentService {

    private final CommentFetcher fetcher;
    private final CsvExporter exporter;

    public CommentService(CommentFetcher fetcher, CsvExporter exporter) {
        this.fetcher = fetcher;
        this.exporter = exporter;
    }

    public void collectAndExport(CollectRequest request) {
        List<Comment> comments = fetcher.fetchComments(request);
        exporter.export(comments, request.getOutputPath());
    }
}