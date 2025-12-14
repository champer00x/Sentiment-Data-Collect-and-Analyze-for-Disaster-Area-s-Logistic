package com.collector.UI;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    // ====== CONTENT ======
    @FXML private StackPane contentPane;

    // ====== MENU ======
    @FXML private Pane rootPane;
    @FXML private VBox menuVBox;
    @FXML private Button btnCrawl;
    @FXML private VBox crawlSubmenu;

    // ====== HOME VIEW ======
    @FXML private ImageView homeImage;
    private List<Node> homeNodes;

    private static final double MENU_WIDTH = 240;
    private static final double VISIBLE_PART = 60;
    private static final double ACTIVATION_ZONE = 80;

    private TranslateTransition tt;
    private boolean collapsed = true;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        System.out.println("[MainController] initialize");

        // ===== 1. Setup menu fly-out như cũ =====
        if (rootPane == null || menuVBox == null) {
            System.err.println("[MainController] rootPane hoặc menuVBox == null");
            return;
        }

        menuVBox.setPrefWidth(MENU_WIDTH);
        menuVBox.setTranslateX(-(MENU_WIDTH - VISIBLE_PART)); // trượt vào, còn 60px

        setCollapsed(true);

        tt = new TranslateTransition(Duration.millis(250), menuVBox);

        rootPane.setOnMouseMoved(event -> {
            double x = event.getSceneX();

            // mở menu
            if (x <= ACTIVATION_ZONE && collapsed) {
                tt.stop();
                setCollapsed(false);
                tt.setToX(0);
                tt.play();
                collapsed = false;
            }
            // thu menu
            else if (x > MENU_WIDTH && !collapsed) {
                if (crawlSubmenu != null && crawlSubmenu.isVisible()) {
                    return;
                }

                tt.stop();
                tt.setToX(-(MENU_WIDTH - VISIBLE_PART));
                tt.setOnFinished(e -> {
                    setCollapsed(true);
                    tt.setOnFinished(null);
                });
                tt.play();
                collapsed = true;
            }
        });

        // ===== 2. Lưu lại TOÀN BỘ view HOME gốc =====
        if (contentPane != null && !contentPane.getChildren().isEmpty()) {
            homeNodes = new ArrayList<>(contentPane.getChildren());
        }

        // ===== 3. Cho homeImage tự phóng to theo contentPane =====
        if (homeImage != null && contentPane != null) {
            homeImage.fitWidthProperty().bind(contentPane.widthProperty());
            homeImage.fitHeightProperty().bind(contentPane.heightProperty());
            homeImage.setPreserveRatio(false);
        }
    }

    /**
     * Hỗ trợ 2 kiểu menu:
     *  (A) Format cũ: menuVBox -> HBox(ImageView, Button/Label)
     *  (B) Format mới: menuVBox -> Button(graphic=ImageView) (icon-only)
     *
     * collapsed=true: ẩn text (nếu có), GIỮ icon luôn hiện
     */
    private void setCollapsed(boolean collapsed) {
        for (Node row : menuVBox.getChildren()) {

            // =========================
            // (A) FORMAT CŨ: HBox
            // =========================
            if (row instanceof HBox) {
                HBox hbox = (HBox) row;

                for (Node child : hbox.getChildren()) {

                    // Hide/show Button (text) - icon là ImageView riêng nên giữ lại
                    if (child instanceof Button) {
                        child.setVisible(!collapsed);
                        child.setManaged(!collapsed);
                    }

                    // Hide/show Label "Menu"
                    if (child instanceof Label) {
                        Label label = (Label) child;
                        if (label.getText() != null && label.getText().equalsIgnoreCase("Menu")) {
                            label.setVisible(!collapsed);
                            label.setManaged(!collapsed);
                        }
                    }

                    // ImageView icon trong HBox: LUÔN hiển thị
                    if (child instanceof ImageView) {
                        child.setVisible(true);
                        child.setManaged(true);
                    }
                }

                // căn chỉnh giống code mẫu project
                if (collapsed) {
                    hbox.setAlignment(Pos.CENTER_RIGHT);
                    hbox.setPadding(new Insets(0, 12, 0, 0));
                } else {
                    hbox.setAlignment(Pos.CENTER_LEFT);
                    hbox.setPadding(Insets.EMPTY);
                }
            }

            // =========================
            // (B) FORMAT MỚI: Button icon-only (graphic)
            // =========================
            else if (row instanceof Button) {
                Button btn = (Button) row;

                // Icon luôn hiện
                btn.setVisible(true);
                btn.setManaged(true);

                // collapsed -> chỉ hiện icon
                // expanded  -> hiện icon + text (nếu có)
                if (collapsed) {
                    btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                } else {
                    btn.setContentDisplay(ContentDisplay.LEFT);
                }
            }
        }
    }


    // ====== HÀM TIỆN ÍCH: load FXML vào contentPane ======
    private void showInContent(String fxmlName) {
        if (contentPane == null) {
            System.err.println("[MainController] contentPane == null, không load được " + fxmlName);
            return;
        }
        try {
            URL fxmlUrl = getClass().getResource(fxmlName); // tương đối theo package
            System.out.println("[MainController] load: " + fxmlUrl);
            if (fxmlUrl == null) {
                System.err.println("[MainController] Không tìm thấy FXML: " + fxmlName);
                return;
            }
            Parent view = FXMLLoader.load(fxmlUrl);
            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ====== NÚT HOME ======
    @FXML
    private void openHome() {
        System.out.println("[MainController] openHome()");

        if (contentPane == null || homeNodes == null || homeNodes.isEmpty()) {
            System.err.println("[MainController] contentPane hoặc homeNodes == null, không reset được HOME");
            return;
        }
        contentPane.getChildren().setAll(homeNodes);
    }

    // ====== NÚT CRAWL DATA ======
    @FXML
    private void openCrawl() {
        System.out.println("[MainController] openCrawl()");
        showInContent("Crawl.fxml");
    }

    @FXML
    private void toggleCrawlMenu() {
        if (crawlSubmenu == null) return;
        boolean show = !crawlSubmenu.isVisible();
        crawlSubmenu.setVisible(show);
        crawlSubmenu.setManaged(show);
    }

    // ====== NÚT DATA ANALYSIS ======
    @FXML
    private void openDataAnalysis() {
        System.out.println("[MainController] openDataAnalysis()");

        String root = resolveProjectRootFromThisClass();
        System.out.println(">>> projectRoot(UI) = " + root);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("app.fxml"));

            loader.setControllerFactory(type -> {
                try {
                    Object controller = type.getDeclaredConstructor().newInstance();
                    if (controller instanceof DataAnalysisController) {
                        ((DataAnalysisController) controller).setProjectRoot(root);
                    }
                    return controller;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            Parent view = loader.load();
            contentPane.getChildren().setAll(view);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String resolveProjectRootFromThisClass() {
        try {
            java.net.URI uri = MainController.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI();

            java.nio.file.Path p = java.nio.file.Paths.get(uri).toAbsolutePath();

            while (p != null) {
                java.nio.file.Path pom = p.resolve("pom.xml");
                if (java.nio.file.Files.exists(pom)) {
                    String xml = new String(java.nio.file.Files.readAllBytes(pom),
                            java.nio.charset.StandardCharsets.UTF_8);

                    boolean isAggregator =
                            xml.contains("<modules>") ||
                            xml.contains("<packaging>pom</packaging>");

                    if (isAggregator) return p.toString();
                }
                p = p.getParent();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return java.nio.file.Paths.get(System.getProperty("user.dir"))
                .toAbsolutePath().toString();
    }

    @FXML
    private void openCrawlAndFetch() {
        System.out.println("[MainController] openCrawlAndFetch()");
        if (contentPane == null) {
            System.err.println("[MainController] contentPane == null, không load được Crawl.fxml");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Crawl.fxml"));
            Parent view = loader.load();

            CrawlController crawlController = loader.getController();
            contentPane.getChildren().setAll(view);

            crawlController.fetchDataNow();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
