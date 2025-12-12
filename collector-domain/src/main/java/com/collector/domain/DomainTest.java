
package com.collector.domain;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
public class DomainTest {
    public static void main(String[] args) {
        // 1. Tạo một CommentFetcher fake để test (không gọi API thật)
        CommentFetcher fakeFetcher = new CommentFetcher() {
            @Override
            public List<Comment> fetchComments(CollectRequest request) {
                System.out.println("FakeFetcher được gọi với keyword = " + request.getKeyword());
                Comment c1 = new Comment(
                        "demo-1",
                        "user-1",
                        "Demo comment 1 từ " + request.getSource(),
                        request.getStartDate().atStartOfDay().toInstant(ZoneOffset.UTC),
                        request.getSource().name()
                );
                Comment c2 = new Comment(
                        "demo-2",
                        "user-2",
                        "Demo comment 2 từ " + request.getSource(),
                        Instant.now(),
                        request.getSource().name()
                );
                return Arrays.asList(c1, c2);
            }
        };
        CsvExporter exporter = new CsvExporter();
        CommentService service = new CommentService(fakeFetcher, exporter);
        CollectRequest request = new CollectRequest(
                SourceType.YOUTUBE,                    
                "DUMMY_API_KEY",                       
                "test-keyword",                        
                LocalDate.of(2024, 1, 1),              
                LocalDate.of(2024, 1, 2),              
                Paths.get("test-output.csv")          
        );
        RequestValidator validator = new RequestValidator();
        try {
            validator.validate(request);
        } catch (Exception e) {
            System.err.println("Validate lỗi: " + e.getMessage());
            return;
        }
        service.collectAndExport(request);
        System.out.println("✅ Test xong! File CSV đã tạo: " + request.getOutputPath().toAbsolutePath());
        System.out.println("Working dir = " + System.getProperty("user.dir"));

    }
}
