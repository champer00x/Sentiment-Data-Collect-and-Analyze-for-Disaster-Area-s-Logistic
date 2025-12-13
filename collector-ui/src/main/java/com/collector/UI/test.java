
package com.collector.UI;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

public class test extends Application {

    @Override
    public void start(Stage stage) {
        // ---------- LEFT SIDEBAR ----------
        VBox leftPanel = new VBox(12);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setPrefWidth(300);
        leftPanel.setStyle("-fx-background-color: linear-gradient(#232526, #414345);");

        Label title = new Label("Social Media Analyzer");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font(18));

        ComboBox<String> cbDisaster = new ComboBox<>();
        cbDisaster.getItems().addAll("Storm Yagi", "Storm Bualoi", "Storm Matmo");
        cbDisaster.setPromptText("Select Disaster");

        TextField txtKeywords = new TextField();
        txtKeywords.setPromptText("Keywords / Hashtags (comma separated)");

        HBox dateBox = new HBox(8);
        DatePicker dpStart = new DatePicker();
        DatePicker dpEnd = new DatePicker();
        dateBox.getChildren().addAll(dpStart, dpEnd);

        Button btnCollect = new Button("Collect Data");
        btnCollect.setMaxWidth(Double.MAX_VALUE);

        // Small controls
        CheckBox cbTrackSentiment = new CheckBox("Track Sentiment");
        cbTrackSentiment.setSelected(true);
        cbTrackSentiment.setTextFill(Color.WHITE);

        leftPanel.getChildren().addAll(title, cbDisaster, txtKeywords, new Label("Time Window:"), dateBox,
                btnCollect, new Separator(), cbTrackSentiment);

        // style some controls via inline css (simple)
        btnCollect.setStyle("-fx-background-color: #4e8cff; -fx-text-fill: white; -fx-background-radius: 8;");
        cbDisaster.setStyle("-fx-background-rmadius: 6;");
        txtKeywords.setStyle("-fx-background-radius: 6;");

        // ---------- CENTER: TabPane ----------
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Tab 1: Sentiment Timeline (LineChart)
        VBox sentimentTab = new VBox(10);
        sentimentTab.setPadding(new Insets(16));
        Label sentimentLabel = new Label("Sentiment Over Time");
        sentimentLabel.setFont(Font.font(16));

        // create a sample LineChart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setPrefHeight(350);
        lineChart.setLegendVisible(true);
        xAxis.setLabel("Date");
        yAxis.setLabel("Count");

        XYChart.Series<String, Number> posSeries = new XYChart.Series<>();
        posSeries.setName("Positive");
        posSeries.getData().add(new XYChart.Data<>("Day 1", 30));
        posSeries.getData().add(new XYChart.Data<>("Day 2", 45));
        posSeries.getData().add(new XYChart.Data<>("Day 3", 60));
        posSeries.getData().add(new XYChart.Data<>("Day 4", 40));
        posSeries.getData().add(new XYChart.Data<>("Day 5", 55));

        XYChart.Series<String, Number> negSeries = new XYChart.Series<>();
        negSeries.setName("Negative");
        negSeries.getData().add(new XYChart.Data<>("Day 1", 80));
        negSeries.getData().add(new XYChart.Data<>("Day 2", 90));
        negSeries.getData().add(new XYChart.Data<>("Day 3", 75));
        negSeries.getData().add(new XYChart.Data<>("Day 4", 50));
        negSeries.getData().add(new XYChart.Data<>("Day 5", 35));

        lineChart.getData().addAll(posSeries, negSeries);

        sentimentTab.getChildren().addAll(sentimentLabel, lineChart);

        Tab tab1 = new Tab("Sentiment Analysis", sentimentTab);

        // Tab 2: Damage Classification (PieChart)
        VBox damageTab = new VBox(10);
        damageTab.setPadding(new Insets(16));
        Label damageLabel = new Label("Damage Type Frequency");
        damageLabel.setFont(Font.font(16));

        PieChart pieChart = new PieChart();
        pieChart.getData().add(new PieChart.Data("Houses damaged", 45));
        pieChart.getData().add(new PieChart.Data("Affected people", 30));
        pieChart.getData().add(new PieChart.Data("Infrastructure", 15));
        pieChart.getData().add(new PieChart.Data("Personal belongings", 8));
        pieChart.getData().add(new PieChart.Data("Other", 2));
        pieChart.setLabelsVisible(true);
        pieChart.setPrefHeight(350);

        damageTab.getChildren().addAll(damageLabel, pieChart);
        Tab tab2 = new Tab("Damage Classification", damageTab);

        // Tab 3: Raw Data (ListView)
        VBox rawTab = new VBox(10);
        rawTab.setPadding(new Insets(16));
        Label rawLabel = new Label("Raw Social Media Posts");
        rawLabel.setFont(Font.font(16));

        ListView<String> listView = new ListView<>();
        listView.getItems().addAll(
                "[2024-09-06] UserA: Roads flooded near X",
                "[2024-09-07] UserB: My house damaged, need help",
                "[2024-09-08] UserC: Power outage in district 5",
                "[2024-09-09] UserD: Volunteers needed"
        );
        listView.setPrefHeight(350);

        rawTab.getChildren().addAll(rawLabel, listView);
        Tab tab3 = new Tab("Raw Data", rawTab);

        tabPane.getTabs().addAll(tab1, tab2, tab3);

        // ---------- Animation: slide + fade on tab change ----------
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == null) return;
            Node content = newTab.getContent();
            // prepare content for animation
            content.setTranslateX(100);
            content.setOpacity(0);
            // slide from right
            TranslateTransition tt = new TranslateTransition(Duration.millis(360), content);
            tt.setFromX(100);
            tt.setToX(0);
            // fade in
            FadeTransition ft = new FadeTransition(Duration.millis(300), content);
            ft.setFromValue(0);
            ft.setToValue(1);
            // play together
            tt.play();
            ft.play();
        });

        // ---------- Button action: simulate collecting new data (updates charts + list) ----------
        btnCollect.setOnAction(e -> {
            // append sample items to raw list
            listView.getItems().add(0, "[Now] Collected new post: \"Need shelter']");
            // update chart with a random-ish new point (simple simulation)
            posSeries.getData().add(new XYChart.Data<>("Day 6", Math.max(10, (int)(Math.random()*70))));
            negSeries.getData().add(new XYChart.Data<>("Day 6", Math.max(5, (int)(Math.random()*90))));
            // update pie chart sample slice
            for (PieChart.Data d : pieChart.getData()) {
                // small random tweak to show visual change (not meaningful)
                d.setPieValue(Math.max(1, d.getPieValue() + (Math.random()*6 - 3)));
            }
        });

        // ---------- ROOT LAYOUT ----------
        BorderPane root = new BorderPane();
        root.setLeft(leftPanel);
        root.setCenter(tabPane);

        // Simple top bar
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(8, 12, 8, 12));
        topBar.setStyle("-fx-background-color: #0f1720;");
        Label topTitle = new Label("Humanitarian Logistics — Dashboard");
        topTitle.setTextFill(Color.WHITE);
        topTitle.setFont(Font.font(14));
        topBar.getChildren().add(topTitle);
        topBar.setAlignment(Pos.CENTER_LEFT);

        root.setTop(topBar);

        Scene scene = new Scene(root, 1100, 700);
        // simple styling for controls text color in sidebar
        scene.getStylesheets().add("data:,"
                + ".label { -fx-text-fill: white; }"
                + ".list-cell { -fx-font-size: 12px; }"
        );

        stage.setTitle("Humanitarian Social Media Analyzer (Demo)");
        stage.setScene(scene);
        stage.show();

        // Play initial fade-in for first tab content
        Node initContent = tabPane.getTabs().get(0).getContent();
        initContent.setOpacity(0);
        FadeTransition ftInit = new FadeTransition(Duration.millis(350), initContent);
        ftInit.setFromValue(0);
        ftInit.setToValue(1);
        ftInit.play();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
