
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
    @FXML private StackPane contentPane;   // StackPane bên phải menu

    // ====== MENU ======
    @FXML private Pane rootPane;
    @FXML private VBox menuVBox;
    @FXML private Button btnCrawl;
    @FXML private VBox crawlSubmenu;      // nếu chưa dùng cũng không sao

    // ====== HOME VIEW ======
    @FXML private ImageView homeImage;    // fx:id="homeImage" trong main.fxml
    private List<Node> homeNodes;         // lưu TẤT CẢ node ban đầu trong contentPane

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
                    return; // đang mở submenu thì không auto ẩn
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
            // false = luôn phủ kín, không để viền đen
            homeImage.setPreserveRatio(false);
        }
    }

    private void setCollapsed(boolean collapsed) {
        for (Node row : menuVBox.getChildren()) {

            if (row instanceof HBox) {
                HBox hbox = (HBox) row;

                for (Node child : hbox.getChildren()) {

                    // Hide/show Button
                    if (child instanceof Button) {
                        child.setVisible(!collapsed);
                        child.setManaged(!collapsed);
                    }

                    // Hide/show Label with text "Menu"
                    if (child instanceof Label) {
                        Label label = (Label) child;

                        if (label.getText().equalsIgnoreCase("Menu")) {
                            label.setVisible(!collapsed);
                            label.setManaged(!collapsed);
                        }
                    }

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
            URL fxmlUrl = getClass().getResource(fxmlName); // KHÔNG có dấu /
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

        // trả lại toàn bộ children ban đầu (image + tiêu đề + các overlay khác)
        contentPane.getChildren().setAll(homeNodes);
    }

    // ====== NÚT CRAWL DATA ======
    @FXML
    private void openCrawl() {
        System.out.println("[MainController] openCrawl()");
        showInContent("Crawl.fxml");
    }

    // submenu nếu sau này muốn dùng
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
                	String xml = new String(java.nio.file.Files.readAllBytes(pom), java.nio.charset.StandardCharsets.UTF_8);


                    // root multi-module thường có <modules> hoặc <packaging>pom</packaging>
                    boolean isAggregator =
                            xml.contains("<modules>") ||
                            xml.contains("<packaging>pom</packaging>");

                    if (isAggregator) {
                        return p.toString(); // ✅ đây mới là ProjectOOP
                    }
                }
                p = p.getParent();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return java.nio.file.Paths.get(System.getProperty("user.dir"))
                .toAbsolutePath().toString();
    }



	// ====== NÚT FETCH DATA TỪ MENU CHÍNH ======
    @FXML
    private void openCrawlAndFetch() {
        System.out.println("[MainController] openCrawlAndFetch()");
        if (contentPane == null) {
            System.err.println("[MainController] contentPane == null, không load được Crawl.fxml");
            return;
        }

        try {
            // Dùng FXMLLoader để lấy cả View + Controller
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Crawl.fxml")); // tương đối theo package com.collector.UI
            Parent view = loader.load();

            // Lấy controller của Crawl.fxml
            CrawlController crawlController = loader.getController();

            // Show view crawl lên contentPane
            contentPane.getChildren().setAll(view);

            // Gọi hàm crawl luôn (bạn sẽ tạo hàm này trong CrawlController)
            crawlController.fetchDataNow();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
