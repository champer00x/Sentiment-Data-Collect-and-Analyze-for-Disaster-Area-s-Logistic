package com.collector.domain;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/**
 * CLEANER ở Domain chỉ làm nhiệm vụ:
 * - mở file CSV
 * - đọc comment
 * - gọi TextPreprocessor (không biết implement là gì)
 * - ghi ra file cleaned
 *
 * Domain KHÔNG được phụ thuộc module preprocessor!
 */
public class CleanerService {

    private final TextPreprocessor processor;

    public CleanerService(TextPreprocessor processor) {
        this.processor = processor;
    }

    /** Escape text to CSV format */
    private static String toCsv(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    /**
     * Clean file youtube-output.csv
     *
     * @param inputCsv file CSV xuất từ collector-youtube
     * @param theme    (vd "yagi")
     * @return path của file cleaned
     * @throws CsvValidationException 
     */
    public Path cleanYoutubeFile(Path inputCsv, String theme) throws CsvValidationException {

        Path output = Paths.get("cleaned_" + theme + ".csv");

        try (
                CSVReader reader = new CSVReader(
                        new FileReader(inputCsv.toFile(), StandardCharsets.UTF_8)
                );
                BufferedWriter writer = Files.newBufferedWriter(
                        output,
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING
                )
        ) {

            String[] row;
            boolean first = true;

            while ((row = reader.readNext()) != null) {

                // bỏ dòng header
                if (first) {
                    first = false;
                    continue;
                }

                // Youtube output format:
                // 0:id, 1:author, 2:subreddit, 3:title, 4:body, 5:link, 6:createdAt, 7:source
                String raw = row[4];
                String createdAt = row[6];

                // clean text thông qua TextPreprocessor
                String cleaned = processor.process(raw);

                // ghi dòng mới
                writer.write(toCsv(raw));          writer.write(',');
                writer.write(toCsv(createdAt));    writer.write(',');
                writer.write(toCsv(theme));        writer.write(',');
                writer.write(toCsv(""));           writer.write(',');
                writer.write(toCsv(cleaned));
                writer.newLine();
            }

            System.out.println("✔ CLEAN DONE → " + output.toAbsolutePath());

        } catch (IOException e) {
            throw new RuntimeException("CleanerService bị lỗi khi xử lý file: " + inputCsv, e);
        }

        return output;
    }
}
