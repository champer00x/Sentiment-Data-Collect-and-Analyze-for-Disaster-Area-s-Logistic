package com.collector.domain;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CsvColumnExtractor {

    /**
     * Trích toàn bộ dữ liệu ở 1 cột (ví dụ cột C = index 2) từ file CSV sang file TXT.
     *
     * @param csvPath      đường dẫn file CSV input
     * @param txtPath      đường dẫn file TXT output
     * @param columnIndex  chỉ số cột (0-based) → cột C = 2
     * @param hasHeader    true nếu CSV có header (bỏ qua dòng đầu)
     */
    public static void extractColumnToTxt(Path csvPath,
                                          Path txtPath,
                                          int columnIndex,
                                          boolean hasHeader) throws IOException {

        // Tạo thư mục cha nếu chưa tồn tại
        if (txtPath.getParent() != null) {
            Files.createDirectories(txtPath.getParent());
        }

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8);
             BufferedWriter writer = Files.newBufferedWriter(txtPath, StandardCharsets.UTF_8)) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                // Nếu có header thì bỏ qua dòng đầu tiên
                if (firstLine && hasHeader) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;

                // Cách đơn giản: split theo dấu phẩy
                // ⚠ Nếu CSV có dấu phẩy trong chuỗi và được bao bằng dấu " thì nên dùng thư viện CSV
                String[] columns = line.split(",", -1); // -1 để giữ cả cột trống

                if (columns.length > columnIndex) {
                    String value = columns[columnIndex].trim();
                    writer.write(value);
                    writer.newLine();
                }
            }
        }
    }

    // Ví dụ chạy nhanh từ main
    public static void main(String[] args) throws IOException {
        Path csv = Paths.get("C:\\Users\\ADMIN\\eclipse-ver2\\ProjectOOP\\collector-youtube\\youtube-output.csv");    // đường dẫn file CSV
        Path txt = Paths.get("data/output_colC.txt"); // file TXT muốn tạo

        // cột C = index 2 (A=0, B=1, C=2), giả sử CSV có header
        extractColumnToTxt(csv, txt, 4, true);

        System.out.println("Done! Đã xuất cột C sang " + txt.toAbsolutePath());
    }
}
