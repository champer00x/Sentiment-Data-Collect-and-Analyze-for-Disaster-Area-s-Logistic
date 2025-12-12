package com.collector.UI;

import com.app.model.DataRow;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.util.Optional;

/**
 * Helper class for common UI operations.
 * Provides factory methods for UI components and dialogs.
 */
public final class UIHelper {
    
    private UIHelper() {
        // Prevent instantiation
    }

    // ==================== Dialogs ====================

    /**
     * Show an information alert dialog
     */
    public static void showInfo(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    /**
     * Show a warning alert dialog
     */
    public static void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    /**
     * Show an error alert dialog
     */
    public static void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    /**
     * Show a confirmation dialog
     */
    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ==================== File Choosers ====================

    /**
     * Show file open dialog for CSV files
     */
    public static File showOpenCSVDialog(Window owner, String title) {
        FileChooser fileChooser = createCSVFileChooser(title);
        return fileChooser.showOpenDialog(owner);
    }

    /**
     * Show file save dialog for CSV files
     */
    public static File showSaveCSVDialog(Window owner, String title) {
        FileChooser fileChooser = createCSVFileChooser(title);
        return fileChooser.showSaveDialog(owner);
    }

    private static FileChooser createCSVFileChooser(String title) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        return fileChooser;
    }

    // ==================== Table Cell Factories ====================

    /**
     * Create a wrapping cell factory for TableColumn
     */
    public static TableCell<DataRow, String> createWrappingCell(Pos alignment) {
        return new TableCell<DataRow, String>() {
            private final Text text = new Text();
            private boolean initialized = false;
            
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                // Initialize binding only once when column is available
                if (!initialized && getTableColumn() != null) {
                    text.getStyleClass().add("table-cell-text");
                    text.wrappingWidthProperty().bind(getTableColumn().widthProperty().subtract(10));
                    setGraphic(text);
                    setPrefHeight(Control.USE_COMPUTED_SIZE);
                    setAlignment(alignment);
                    initialized = true;
                }
                
                if (empty || item == null || item.isEmpty()) {
                    text.setText("");
                } else {
                    text.setText(item);
                }
            }
        };
    }

    /**
     * Create a centered wrapping cell
     */
    public static TableCell<DataRow, String> createCenteredWrappingCell() {
        return createWrappingCell(Pos.CENTER);
    }

    /**
     * Create a left-aligned wrapping cell
     */
    public static TableCell<DataRow, String> createLeftWrappingCell() {
        return createWrappingCell(Pos.TOP_LEFT);
    }
    
    /**
     * Create a sentiment cell with colored background
     */
    public static TableCell<DataRow, String> createSentimentCell() {
        return new TableCell<DataRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                // Reset style
                setText(null);
                setGraphic(null);
                setStyle("");
                
                if (empty || item == null || item.isEmpty()) {
                    return;
                }
                
                setText(item);
                setAlignment(Pos.CENTER);
                
                // Apply color based on sentiment
                String baseStyle = "-fx-font-weight: bold; -fx-padding: 5px;";
                switch (item.toLowerCase()) {
                case "positive":
                    setStyle(baseStyle +
                        "-fx-background-color: #d4edda; -fx-text-fill: #155724;");
                    break;

                case "neutral":
                    setStyle(baseStyle +
                        "-fx-background-color: #fff3cd; -fx-text-fill: #856404;");
                    break;

                case "negative":
                    setStyle(baseStyle +
                        "-fx-background-color: #f8d7da; -fx-text-fill: #721c24;");
                    break;

                default:
                    setStyle("");
                    break;
            }

            }
        };
    }
    
    /**
     * Create a category cell with colored badge style
     */
    public static TableCell<DataRow, String> createCategoryCell() {
        return new TableCell<DataRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                setText(null);
                setGraphic(null);
                setStyle("");
                
                if (empty || item == null || item.isEmpty()) {
                    return;
                }
                
                setText(item);
                setAlignment(Pos.CENTER_LEFT);
                
                // Get color based on category hash for consistent colors
                String color = getCategoryColor(item);
                setStyle("-fx-background-color: " + color + "22; " + // 22 = transparency
                        "-fx-text-fill: " + color + "; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 3px 8px; " +
                        "-fx-background-radius: 3px;");
            }
            
            private String getCategoryColor(String category) {
                if (category == null) return "#6c757d";

                String c = category.toLowerCase();
                switch (c) {
                    case "sản phẩm":
                    case "product":
                        return "#3498db";

                    case "dịch vụ":
                    case "service":
                        return "#9b59b6";

                    case "giao hàng":
                    case "delivery":
                        return "#e67e22";

                    case "giá cả":
                    case "price":
                        return "#27ae60";

                    case "chất lượng":
                    case "quality":
                        return "#1abc9c";

                    case "hỗ trợ":
                    case "support":
                        return "#e74c3c";

                    case "khác":
                    case "other":
                        return "#95a5a6";

                    default:
                        String[] colors = {
                            "#3498db", "#9b59b6", "#e67e22", "#27ae60",
                            "#1abc9c", "#e74c3c", "#f39c12", "#2ecc71"
                        };
                        int hash = Math.abs(c.hashCode());
                        return colors[hash % colors.length];
                }
            }

        };
    }

    // ==================== Progress Formatting ====================

    /**
     * Format progress as percentage string
     */
    public static String formatProgress(double progress) {
        int percentage = (int) (progress * 100);
        return percentage + "%";
    }

    /**
     * Format row count
     */
    public static String formatCount(long count) {
        return String.valueOf(count);
    }

    /**
     * Format percentage with one decimal
     */
    public static String formatPercentage(double value) {
        return String.format("%.1f%%", value);
    }
}
