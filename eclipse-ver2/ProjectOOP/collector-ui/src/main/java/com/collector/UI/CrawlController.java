package com.collector.UI;

import com.collector.domain.CleanerService;
import com.collector.domain.CollectRequest;
import com.collector.domain.CommentFetcher;
import com.collector.domain.CommentService;
import com.collector.domain.CsvExporter;
import com.collector.domain.RequestValidator;
import com.collector.domain.SourceType;
import com.collector.domain.TextPreprocessor;
import com.collector.youtube.YoutubeCommentFetcher;
import com.project.preprocessing.LocalAdvancedPreprocessorAdapter;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.web.WebView;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class CrawlController implements Initializable {

    // ====== UI BÊN FXML ======
    @FXML private WebView webView;

    @FXML private TextField txtProjectName;
    @FXML private ComboBox<String> cbDisasterType;
    @FXML private TextField txtRegion;
    @FXML private TextField txtKeywords;

    @FXML private CheckBox cbYoutube;
    @FXML private CheckBox cbReddit;
    @FXML private CheckBox cbOthers;
    @FXML private TextField txtOtherSource;

    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;

    @FXML private TextArea txtNotes;
    @FXML private Label statusLabel;


    // ====== SERVICE YOUTUBE (dùng lại nhiều lần) ======
    private final CommentService youtubeService;
    private final RequestValidator validator = new RequestValidator();

    // TODO: tốt nhất để trong file config, tạm thời hard-code giống YoutubeTest
    private static final String YT_API_KEY = "AIzaSyBOOhH2f8erhQz-R67N5GY6DBJC_vnMMmw";

    public CrawlController() {
        CommentFetcher yt = new YoutubeCommentFetcher();
        CsvExporter exporter = new CsvExporter();
        this.youtubeService = new CommentService(yt, exporter);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("[CrawlController] initialize");

        // ví dụ: fill sẵn disaster type
        cbDisasterType.getItems().addAll("Storm", "Flood", "Drought", "Earthquake");

        // mặc định tick YouTube
        cbYoutube.setSelected(true);
    }

    // =========================================================
    //  HÀM CORE: GIỐNG YoutubeTest nhưng lấy data từ UI
    // =========================================================
    public void fetchDataNow() {
        System.out.println("[CrawlController] fetchDataNow()");

        String keywords = txtKeywords.getText();
        if (keywords == null || keywords.trim().isEmpty()) {
            showAlert("Missing keywords", "Please enter keywords before crawling.");
            return;
        }


        LocalDate from = dpFrom.getValue();
        LocalDate to = dpTo.getValue();

        if (from == null || to == null) {
            showAlert("Missing dates", "Please select FROM and TO dates.");
            return;
        }

        // ===== 2) Chuẩn bị file CSV output =====
        Path outDir = Paths.get("output");
        try {
            if (!Files.exists(outDir)) Files.createDirectories(outDir);
        } catch (Exception e) {
            showAlert("Error", "Cannot create output folder.");
            return;
        }

        Path csvPath = outDir.resolve("youtube-" + System.currentTimeMillis() + ".csv");

        // ===== 3) Tạo CollectRequest =====
        CollectRequest request = new CollectRequest(
                SourceType.YOUTUBE,
                YT_API_KEY,
                keywords,
                from,
                to,
                csvPath
        );

        try {
            validator.validate(request);
        } catch (Exception e) {
            showAlert("Invalid Request", e.getMessage());
            return;
        }

        // ===== 4) Chạy CRAWL + CLEAN trong Task để không đứng UI =====
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {

                // ---- 4.1 Crawl ----
                updateMessage("🔍 Crawling YouTube...");
                youtubeService.collectAndExport(request);

                // ---- 4.2 Clean ----
                updateMessage("✨ Cleaning data...");

                TextPreprocessor pre = new LocalAdvancedPreprocessorAdapter();
                CleanerService cleaner = new CleanerService(pre);

                Path cleanedFile = cleaner.cleanYoutubeFile(csvPath, request.getKeyword());

                updateMessage("🎉 DONE!\nCleaned file: " + cleanedFile.toAbsolutePath());
                return null;
            }
        };
        statusLabel.textProperty().bind(task.messageProperty());
        task.setOnSucceeded(e -> {
            showAlert("Done", 
                    "✔ Crawled:\n" + csvPath.toAbsolutePath() + 
                    "\n\n✔ Cleaned:\n" + Paths.get("cleaned_"+request.getKeyword()+".csv").toAbsolutePath()
            );

            String q = keywords.trim().replace(" ", "+");
            webView.getEngine().load("https://www.google.com/search?q=" + q);
        });
        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            ex.printStackTrace();
            showAlert("Error", ex.getMessage());
        });
        new Thread(task).start();
    }
    @FXML
    private void onFetchClick() {
        fetchDataNow();
    }

    @FXML
    private void onCancelClick() {
        txtProjectName.clear();
        cbDisasterType.setValue(null);
        txtRegion.clear();
        txtKeywords.clear();
        cbYoutube.setSelected(true);
        cbReddit.setSelected(false);
        cbOthers.setSelected(false);
        txtOtherSource.clear();
        dpFrom.setValue(null);
        dpTo.setValue(null);
        txtNotes.clear();
    }
    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }
}
