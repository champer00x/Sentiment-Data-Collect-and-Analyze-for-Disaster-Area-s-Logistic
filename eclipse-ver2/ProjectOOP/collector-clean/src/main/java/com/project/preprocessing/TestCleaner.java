package com.project.preprocessing;

import com.opencsv.CSVReader;

import java.io.FileReader;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class TestCleaner {

    // Hàm escape CSV giống trong CsvExporter
    private static String toCsv(String s) {
        if (s == null) return "\"\"";
        String escaped = s.replace("\"", "\"\""); // escape dấu "
        return "\"" + escaped + "\"";
    }

    public static void main(String[] args) {
        IPreprocessor processor = new AdvancedPreprocessor();

        String inputFilePath  = "C:/Users/ADMIN/eclipse-ver2/ProjectOOP/collector-youtube/youtube-output.csv";
        Path   outputPath     = Paths.get("cleaned_themkey.csv");
        String theme = "yagi";

        try (
            CSVReader reader = new CSVReader(new FileReader(inputFilePath, StandardCharsets.UTF_8));
            BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)
        ) {
            // Nếu muốn BOM + header thì mở 2 dòng dưới, còn không thì bỏ:
            // writer.write('\uFEFF');
            // writer.write("raw,createdAt,theme,cleaned"); writer.newLine();

            String[] row;
            boolean first = true;
            while ((row = reader.readNext()) != null) {
                // Bỏ dòng header của youtube-output.csv
                if (first) {
                    first = false;
                    continue;
                }

                // Giả sử youtube-output.csv (từ CsvExporter) có format:
                // 0:id, 1:author, 2:subreddit, 3:title, 4:body, 5:link, 6:createdAt, 7:source
                String rawBody   = row[4]; // text gốc
                String createdAt = row[6]; // "2024-09-09T12:12:15Z" hoặc tương tự

                // TIỀN XỬ LÝ: themkey / cleaned text
                String cleaned = processor.process(rawBody);

                // GHI RA FILE THEO ĐÚNG FORMAT BẠN MUỐN:
                // col A: raw comment
                // col B: createdAt (có thể chỉ lấy phần ngày nếu thích)
                // col C: theme (yagi)
                // col D: để trống
                // col E: cleaned text

                writer.write(toCsv(rawBody));      
                writer.write(',');                 
                writer.write(toCsv(createdAt));    
                writer.write(',');
                writer.write(toCsv(theme));        // C
                writer.write(',');
                writer.write(toCsv(""));           // D (trống)
                writer.write(',');
                writer.write(toCsv(cleaned));      // E
                writer.newLine();
            }

            System.out.println("✅ Đã tạo file: " + outputPath.toAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
