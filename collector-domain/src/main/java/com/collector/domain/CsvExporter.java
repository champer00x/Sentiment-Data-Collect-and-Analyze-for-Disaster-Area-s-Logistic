package com.collector.domain;



import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CsvExporter {

    private static final DateTimeFormatter DATE_TIME_FMT =
            DateTimeFormatter.ISO_INSTANT;

    public void export(List<Comment> comments, Path outputPath) {
        try {
            writeCsv(comments, outputPath);
            System.out.println("✅ Đã ghi CSV: " + outputPath.toAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Failed to write CSV: " + outputPath + ": " + e.getMessage(), e);
        }
    }

    private void writeCsv(List<Comment> comments, Path outputPath) throws IOException {
        try (Writer writer = new BufferedWriter(
                new OutputStreamWriter(Files.newOutputStream(outputPath), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            writer.write("id,author,subreddit,title,body,link,createdAt,source\n");

            for (Comment c : comments) {
                String id = c.getId();
                String author = c.getAuthor() != null ? c.getAuthor() : "";
                String source = c.getSource() != null ? c.getSource() : "";
                String createdAt = c.getCreatedAt() != null
                        ? DATE_TIME_FMT.format(c.getCreatedAt())
                        : "";
                String subreddit = "";
                String title = "";
                String body = c.getText() != null ? c.getText() : "";
                String link = "";
                if ("REDDIT".equalsIgnoreCase(source)) {
                    String raw = c.getText() != null ? c.getText() : "";
                    String[] parts = raw.split("\\n\\n");
                    if (parts.length > 0) {
                        String first = parts[0];
                        if (first.startsWith("[") && first.contains("]")) {
                            int end = first.indexOf(']');
                            subreddit = first.substring(1, end).trim();
                            title = first.substring(end + 1).trim();
                        } else {
                            title = first.trim();
                        }
                    }

                    if (parts.length >= 3) {
                        body = parts[1].trim();                 
                        link = parts[parts.length - 1].trim();  
                    } else if (parts.length == 2) {
                        body = "";
                        link = parts[1].trim();
                    } else {
                        body = raw;
                    }
                } else {
                    body = c.getText() != null ? c.getText() : "";
                    if (id != null && id.startsWith("http")) {
                        link = id;
                    }
                }

                writer.write(toCsv(id));
                writer.write(',');
                writer.write(toCsv(author));
                writer.write(',');
                writer.write(toCsv(subreddit));
                writer.write(',');
                writer.write(toCsv(title));
                writer.write(',');
                writer.write(toCsv(body));
                writer.write(',');
                writer.write(toCsv(link));
                writer.write(',');
                writer.write(toCsv(createdAt));
                writer.write(',');
                writer.write(toCsv(source));
                writer.write('\n');
            }
        }
    }
    private String toCsv(String s) {
        if (s == null) return "\"\"";
        String escaped = s.replace("\"", "\"\""); // escape dấu "
        return "\"" + escaped + "\"";
    }
}
