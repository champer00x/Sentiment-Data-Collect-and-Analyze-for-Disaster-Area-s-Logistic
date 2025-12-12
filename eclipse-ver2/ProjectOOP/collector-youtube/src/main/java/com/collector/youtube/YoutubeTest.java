package com.collector.youtube;

import com.collector.domain.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

public class YoutubeTest {
    public static void main(String[] args) throws Exception {
        // 1. Định nghĩa đường dẫn file CSV & TXT
        Path csvPath = Paths.get("youtube-output.csv");          // file CSV xuất ra
        CommentFetcher yt = new YoutubeCommentFetcher();
        CsvExporter exporter = new CsvExporter();
        CommentService service = new CommentService(yt, exporter);
        CollectRequest request = new CollectRequest(
                SourceType.YOUTUBE,
                "AIzaSyBOOhH2f8erhQz-R67N5GY6DBJC_vnMMmw",  
                "facebook",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 20),
                csvPath                                      // output CSV
        );

        new RequestValidator().validate(request);
        service.collectAndExport(request);
        System.out.println("✔ Test Youtube OK — file CSV đã tạo: " +
                request.getOutputPath().toAbsolutePath());
    }
}
