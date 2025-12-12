package com.collector.youtube;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

import com.collector.domain.*;

public class YoutubeCollector {

    public Path crawlYoutube(String keyword, LocalDate start, LocalDate end) {

        CommentFetcher fetcher = new YoutubeCommentFetcher();
        CsvExporter exporter = new CsvExporter();

        CommentService service = new CommentService(fetcher, exporter);

        Path output = Paths.get("youtube-output.csv");

        CollectRequest request = new CollectRequest(
                SourceType.YOUTUBE,
                "AIzaSyBOOhH2f8erhQz-R67N5GY6DBJC_vnMMmw",
                keyword,
                start,
                end,
                output
        );

        new RequestValidator().validate(request);
        service.collectAndExport(request);

        return output;
    }
}
