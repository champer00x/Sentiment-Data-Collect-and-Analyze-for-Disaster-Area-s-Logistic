package com.collector.UI;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.app.config.AppConstants;
import com.app.handler.AnalysisHandler;
import com.app.handler.FilterHandler;
import com.app.model.AnalysisResult;
import com.app.model.DataRow;
import com.app.service.AnalysisService;
import com.app.util.FileUtils;
import com.collector.domain.EventBus;
import com.collector.domain.EventType;
import com.collector.domain.ProgressData;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/**
 * Main controller - Thin coordinator using Handler pattern.
 * 
 * Architecture:
 * - FileHandler: File selection and validation
 * - AnalysisHandler: Analysis operations
 * - FilterHandler: Data filtering and search
 * - EventBus: Decoupled event communication
 * - ChartManager: Chart updates
 * 
 * This controller only:
 * 1. Binds FXML components
 * 2. Routes user actions to appropriate handlers
 * 3. Coordinates between handlers when needed
 */
public class DataAnalysisController {
	

	public void setProjectRoot(String projectRoot) {
	    this.projectRoot = projectRoot;
	}

    
    // ==================== FXML Injected Components ====================
    
    // File selection
    @FXML private TextField inputFileField;
    @FXML private Button browseInputBtn;
    
    // Analysis controls
    @FXML private Button analyzeBtn;
    @FXML private Button pauseBtn;
    @FXML private Button stopBtn;
    
    // Progress
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private Label progressDetailLabel;
    @FXML private Label progressPercentLabel;
    @FXML private TextArea logArea;
    
    // Date filters & Search
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Button filterBtn;
    @FXML private TextField searchField;
    
    // Status labels
    @FXML private Label tableStatusLabel;
    @FXML private Label filterStatusLabel;
    
    // Charts
    @FXML private ComboBox<String> chartTypeCombo;
    @FXML private ComboBox<String> timeGroupCombo;
    @FXML private HBox timeGroupBox;
    @FXML private StackPane chartContainer;
    @FXML private PieChart sentimentPieChart;
    @FXML private PieChart categoryPieChart;
    @FXML private BarChart<String, Number> categoryBarChart;
    @FXML private BarChart<String, Number> sentimentBarChart;
    @FXML private LineChart<String, Number> sentimentTimeChart;
    @FXML private LineChart<String, Number> categoryTimeChart;
    @FXML private CategoryAxis categoryXAxis;
    @FXML private NumberAxis categoryYAxis;
    
    // Table
    @FXML private TableView<DataRow> resultsTable;
    @FXML private TableColumn<DataRow, String> dateColumn;
    @FXML private TableColumn<DataRow, String> textColumn;
    @FXML private TableColumn<DataRow, String> keywordColumn;
    @FXML private TableColumn<DataRow, String> sentimentColumn;
    @FXML private TableColumn<DataRow, String> categoryColumn;
    
    // Summary cards
    @FXML private Label totalRecordsLabel;
    @FXML private Label positiveCountLabel;
    @FXML private Label neutralCountLabel;
    @FXML private Label negativeCountLabel;
    
    // ==================== Handlers & Managers ====================
    
    private String projectRoot;
    private FileHandler fileHandler;
    private AnalysisHandler analysisHandler;
    private FilterHandler filterHandler;
    private ChartManager chartManager;
    private EventBus eventBus;
    
    // ==================== Initialization ====================
    
    @FXML
    public void initialize() {
        // Resolve project root
    	if (projectRoot == null || projectRoot.trim().isEmpty()) {
    	    projectRoot = FileUtils.findProjectRoot();
    	}

        
        // Initialize EventBus
        eventBus = EventBus.getInstance();
        
        // Initialize handlers
        initializeHandlers();
        
        // Setup UI components
        setupTableColumns();
        setupChartComboBox();
        setupSearchField();
        setupButtonStates();
        setupEventSubscriptions();
        
        // Set default input path
        fileHandler.setInputFile( AppConstants.DEFAULT_INPUT_FILE);
        
        // Log initialization
        logToConsole("✅ Initialized successfully!");
        logToConsole("📂 Project root: " + projectRoot);
        Platform.runLater(() -> {
            chartManager.showChartType(chartTypeCombo.getValue());
        });
        
        if (AnalysisService.isPythonAvailable()) {
            logToConsole("✅ Python: " + AnalysisService.getPythonVersion());
        } else {
            logToConsole("❌ Python not found!");
        }
    }
    
    private void initializeHandlers() {
        // File handler
        fileHandler = new FileHandler(this::getWindow);
        
        // Analysis handler
        analysisHandler = new AnalysisHandler(projectRoot);
        
        // Filter handler
        filterHandler = new FilterHandler();
        
        // Chart manager with all 6 chart types
        chartManager = new ChartManager(
            sentimentPieChart, sentimentBarChart, categoryBarChart,
            categoryPieChart, sentimentTimeChart, categoryTimeChart
        );
    }
    
    private void setupEventSubscriptions() {
        eventBus.subscribe(EventType.ANALYSIS_STARTED, data -> {
            Platform.runLater(() -> {
                setUIEnabled(false);
                if (stopBtn != null) stopBtn.setDisable(false);
                if (pauseBtn != null) {
                    pauseBtn.setDisable(false);
                    pauseBtn.setText("⏸ Pause");
                }
                progressBar.setProgress(0);
                if (logArea != null) logArea.clear();
            });
        });
        
        
                

        
        eventBus.subscribe(EventType.ANALYSIS_COMPLETED, data -> {
            System.out.println("📥 ANALYSIS_COMPLETED event received, data type: " + 
                (data != null ? data.getClass().getName() : "null"));
            if (data instanceof java.util.List) {
                @SuppressWarnings("unchecked")
                final java.util.List<DataRow> rows = (java.util.List<DataRow>) data;

                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        onAnalysisCompleted(rows);
                    }
                });
            } else {
                System.out.println("⚠ Data is NOT a List! Type: " + (data != null ? data.getClass() : "null"));
            }

        });
        
        eventBus.subscribe(EventType.ANALYSIS_FAILED, data -> {
            Platform.runLater(() -> {
                setUIEnabled(true);
                if (stopBtn != null) stopBtn.setDisable(true);
                if (pauseBtn != null) pauseBtn.setDisable(true);
                progressBar.setProgress(0);
                updateProgress(AppConstants.STATUS_FAILED, (String) data, 0);
                UIHelper.showError("Error", (String) data);
            });
        });
        
        eventBus.subscribe(EventType.ANALYSIS_STOPPED, data -> {
            Platform.runLater(() -> {
                setUIEnabled(true);
                if (stopBtn != null) stopBtn.setDisable(true);
                if (pauseBtn != null) pauseBtn.setDisable(true);
                progressBar.setProgress(0);
                updateProgress(AppConstants.STATUS_CANCELLED, "Analysis stopped by user", 0);
            });
        });
        
        eventBus.subscribe(EventType.ANALYSIS_PAUSED, data -> {
            Platform.runLater(() -> {
                if (pauseBtn != null) pauseBtn.setText("▶ Resume");
                statusLabel.setText("⏸ Paused");
            });
        });
        
        eventBus.subscribe(EventType.ANALYSIS_RESUMED, data -> {
            Platform.runLater(() -> {
                if (pauseBtn != null) pauseBtn.setText("⏸ Pause");
                statusLabel.setText(AppConstants.STATUS_ANALYZING);
            });
        });
        
        eventBus.subscribe(EventType.UI_LOG_MESSAGE, data -> {
            logToConsole((String) data);
        });
        
        eventBus.subscribe(EventType.INPUT_FILE_SELECTED, data -> {
            Platform.runLater(() -> inputFileField.setText((String) data));
        });
    }
    
    private void setupTableColumns() {

        // ✅ output.csv chỉ có cleaned_body, sentiment, category
        // => Ẩn Date + Keyword để khỏi lệch cột
        dateColumn.setVisible(false);
        

        keywordColumn.setVisible(false);
        

        // Giữ lại 3 cột chính
        textColumn.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getCleanedBody()));

        sentimentColumn.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getSentiment()));

        categoryColumn.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getCategory()));

        // Nếu muốn, vẫn có thể giữ style factories
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        textColumn.setCellFactory(col -> UIHelper.createLeftWrappingCell());
        sentimentColumn.setCellFactory(col -> UIHelper.createSentimentCell());
        categoryColumn.setCellFactory(col -> UIHelper.createCategoryCell());
    }

    
    private void setupChartComboBox() {
        chartTypeCombo.getItems().addAll(ChartManager.getChartTypes());
        chartTypeCombo.setValue(AppConstants.CHART_PIE);
        
        // Setup time grouping options (only for line charts)
        if (timeGroupCombo != null) {
            timeGroupCombo.getItems().addAll(ChartManager.getTimeGroupOptions());
            timeGroupCombo.setValue(ChartManager.TIME_GROUP_DAY);
        }
    }
    
    private void setupSearchField() {
        if (searchField != null) {
            searchField.setOnAction(e -> searchResults());
        }
    }
    
    private void setupButtonStates() {
        if (stopBtn != null) stopBtn.setDisable(true);
        if (pauseBtn != null) pauseBtn.setDisable(true);
    }
    
    // ==================== FXML Action Handlers ====================
    
    @FXML
    private void browseInputFile() {
        File file = fileHandler.browseInputFile();
        if (file != null) {
            logToConsole("📂 Selected input: " + file.getName());
        }
    }
    
    @FXML
    private void runAnalysis() {
        if (analysisHandler.isRunning()) {
            UIHelper.showInfo("Notice", "Analysis is already running. Please stop it first.");
            return;
        }
        
        String inputFile = inputFileField.getText();
        String outputFile = getOutputPath();
        
        // Validate using FileHandler
        fileHandler.setInputFile(inputFile);
        String validation = fileHandler.validateInput();
        if (validation != null) {
            UIHelper.showError("Error", validation);
            return;
        }
        
        // Clear console and start
        logToConsole("Starting Analysis...");
        
        // Delegate to handler
        analysisHandler.startAnalysis(inputFile, outputFile);
    }
    
    @FXML
    private void stopAnalysis() {
        analysisHandler.stopAnalysis();
    }
    
    @FXML
    private void pauseAnalysis() {
        analysisHandler.togglePause();
    }
    
    // ==================== Analysis Completion ====================
    
    private void onAnalysisCompleted(List<DataRow> results) {
        System.out.println("🎯 onAnalysisCompleted called with " + results.size() + " results");

        // --- DEBUG: in 3 dòng đầu xem DataRow đang có gì ---
        System.out.println("🎯 onAnalysisCompleted called with " + results.size() + " results");

     // ✅ DEBUG đúng theo schema output.csv: cleaned_body, sentiment, category
     for (int i = 0; i < Math.min(3, results.size()); i++) {
         DataRow r = results.get(i);
         System.out.println(
             "SAMPLE[" + i + "] cleaned=" + r.getCleanedBody() +
             ", sentiment=" + r.getSentiment() +
             ", category=" + r.getCategory()
         );
     }

     // ✅ Normalize: nếu sentiment/category rỗng thì set mặc định để chart không bị 0 data
     for (DataRow r : results) {
         if (r.getSentiment() == null || r.getSentiment().trim().isEmpty()) {
             // nếu DataRow chưa có setter thì bạn làm default ngay lúc parse CSV
             // r.setSentiment("Neutral");
         }
         if (r.getCategory() == null || r.getCategory().trim().isEmpty()) {
             // r.setCategory("Other");
         }
     }


        // --- FIX: filter nhẹ lại để không bị 0 rows ---
        // Chỉ cần có text là giữ lại (sentiment/category có thể null do mapping sai)
        List<DataRow> validResults = results.stream()
            .filter(r -> r.getCleanedBody() != null && !r.getCleanedBody().trim().isEmpty())
            .collect(Collectors.toList());

        System.out.println("📋 Filtered to " + validResults.size() + " rows (removed " +
            (results.size() - validResults.size()) + " empty-text rows)");

        // Store results in filter handler
        filterHandler.setData(validResults);

        // Update table
        resultsTable.getItems().clear();
        resultsTable.getItems().addAll(validResults);
        System.out.println("📋 Table now has " + resultsTable.getItems().size() + " items");

        // Update charts (tạm thời cứ update, ChartManager sẽ tự log nếu thiếu date)
        chartManager.updateAllCharts(validResults);

        // Update summary cards (đếm sentiment null sẽ ra 0, nhưng còn hơn là rỗng)
        updateSummaryCards(validResults);

        updateTableStatus("Loaded " + validResults.size() + " records");

        setUIEnabled(true);
        if (stopBtn != null) stopBtn.setDisable(true);
        if (pauseBtn != null) pauseBtn.setDisable(true);
        progressBar.setProgress(1.0);

        logToConsole("Analysis completed! Total: " + validResults.size() + " records");
    }

    
    // ==================== Filter & Search Operations ====================
    
    @FXML
    private void filterResults() {
        List<DataRow> allData = filterHandler.getAllData();
        if (allData.isEmpty()) {
            UIHelper.showInfo("Notice", "No data to filter!");
            return;
        }
        
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        
        List<DataRow> filtered = filterHandler.filterByDateRange(start, end);
        displayFilteredResults(filtered);
    }
    
    @FXML
    private void searchResults() {
        if (searchField == null) return;
        
        String query = searchField.getText();
        List<DataRow> results = filterHandler.search(query);
        displayFilteredResults(results);
    }
    
    @FXML
    private void resetFilter() {
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        if (searchField != null) searchField.clear();
        
        List<DataRow> allData = filterHandler.resetFilters();
        displayFilteredResults(allData);
    }
    
    // ==================== Display Methods ====================
    
    private void displayFilteredResults(List<DataRow> results) {
        resultsTable.getItems().clear();
        resultsTable.getItems().addAll(results);
        
        FilterHandler.FilterStats stats = filterHandler.getFilterStats();
        updateTableStatus(stats.getDisplayText());
        updateFilterStatus(stats.filteredCount + "/" + stats.totalCount);
    }
    
    private void updateSummaryCards(List<DataRow> rows) {
        int total = rows.size();
        long positive = rows.stream().filter(r -> "Positive".equalsIgnoreCase(String.valueOf(r.getSentiment()))).count();
        long neutral  = rows.stream().filter(r -> "Neutral".equalsIgnoreCase(String.valueOf(r.getSentiment()))).count();
        long negative = rows.stream().filter(r -> "Negative".equalsIgnoreCase(String.valueOf(r.getSentiment()))).count();

        
        if (totalRecordsLabel != null) totalRecordsLabel.setText(UIHelper.formatCount(total));
        if (positiveCountLabel != null) positiveCountLabel.setText(UIHelper.formatCount((int) positive));
        if (neutralCountLabel != null) neutralCountLabel.setText(UIHelper.formatCount((int) neutral));
        if (negativeCountLabel != null) negativeCountLabel.setText(UIHelper.formatCount((int) negative));
    }

    private void updateProgress(String status, String detail, double progress) {
        statusLabel.setText(status);
        if (progressDetailLabel != null) progressDetailLabel.setText(detail);
        if (progressPercentLabel != null) progressPercentLabel.setText(UIHelper.formatProgress(progress));
    }
    
    private void updateTableStatus(String status) {
        if (tableStatusLabel != null) tableStatusLabel.setText(status);
    }
    
    private void updateFilterStatus(String status) {
        if (filterStatusLabel != null) filterStatusLabel.setText(status);
    }
    
    // ==================== Chart Operations ====================
    
    @FXML
    private void changeChartType() {
        String type = chartTypeCombo.getValue();
        if (type != null) {
            chartManager.showChartType(type);
            
            // Show time grouping only for line charts (Overtime)
            boolean isLineChart = type.contains("Overtime") || type.contains("Line");
            if (timeGroupBox != null) {
                timeGroupBox.setVisible(isLineChart);
                timeGroupBox.setManaged(isLineChart);
            }
        }
    }
    
    @FXML
    private void changeTimeGroup() {
        if (timeGroupCombo == null) return;
        String timeGroup = timeGroupCombo.getValue();
        if (timeGroup != null) {
            chartManager.setTimeGroup(timeGroup);
        }
    }
    
    // ==================== UI Helpers ====================
    
    private String getOutputPath() {
        return Paths.get(projectRoot, AppConstants.DEFAULT_OUTPUT_FILE).toString();
    }
    
    
    private Window getWindow() {
        return inputFileField.getScene().getWindow();
    }
    
    private void setUIEnabled(boolean enabled) {
        inputFileField.setDisable(!enabled);
        browseInputBtn.setDisable(!enabled);
        analyzeBtn.setDisable(!enabled);
    }
    
    private void logToConsole(String message) {
        Platform.runLater(() -> {
            if (logArea != null) {
                String timestamp = java.time.LocalTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
                logArea.appendText("[" + timestamp + "] " + message + "\n");
                logArea.setScrollTop(Double.MAX_VALUE);
            }
            if (progressDetailLabel != null) {
                progressDetailLabel.setText(message);
            }
        });
    }
    
    // ==================== Export Operations ====================
    
    @FXML
    private void exportToCSV() {
        exportData("csv", false);
    }
    
    @FXML
    private void exportToExcel() {
        exportData("excel", false);
    }
    
    @FXML
    private void exportToExcelWithStats() {
        exportData("excel", true);
    }
    
    
    private void exportData(String format, boolean includeStats) {
        List<DataRow> dataToExport = resultsTable.getItems();
        
        if (dataToExport == null || dataToExport.isEmpty()) {
            UIHelper.showInfo("No Data", "No data to export. Please run analysis first!");
            return;
        }
        
        Window window = getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Results");
        fileChooser.setInitialDirectory(new File(projectRoot));
        
        if ("csv".equals(format)) {
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
            );
            fileChooser.setInitialFileName("analysis_results.csv");
        } else {
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
            );
            fileChooser.setInitialFileName("analysis_results.xlsx");
        }
        
        File file = fileChooser.showSaveDialog(window);
        if (file == null) return;
        
        try {
            AnalysisResult.Statistics stats = null;
            if (includeStats) {
                AnalysisResult lastResult = analysisHandler.getLastResult();
                if (lastResult != null) {
                    stats = lastResult.getStatistics();
                }
            }
            
            if ("csv".equals(format)) {
                com.app.service.ExportService.exportToCSV(dataToExport, file.getAbsolutePath());
            } else {
                com.app.service.ExportService.exportToExcel(dataToExport, file.getAbsolutePath(), stats);
            }
            
            UIHelper.showInfo("Export Successful", 
                "Data exported successfully to:\n" + file.getAbsolutePath() + 
                "\n\nRecords exported: " + dataToExport.size());
            logToConsole("📤 Exported " + dataToExport.size() + " records to " + file.getName());
            
        } catch (IOException e) {
            UIHelper.showError("Export Failed", "Failed to export data: " + e.getMessage());
            logToConsole("❌ Export failed: " + e.getMessage());
        }
    }
}
