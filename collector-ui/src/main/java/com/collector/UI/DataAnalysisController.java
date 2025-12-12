
package com.collector.UI;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.net.URL;
import java.util.ResourceBundle;

public class DataAnalysisController implements Initializable {

    @FXML
    private TextField searchField;

    @FXML
    private ListView<ProjectLink> projectListView;

    @FXML
    private WebView sheetWebView;

    private FilteredList<ProjectLink> filteredProjects;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initData();
        initFilter();
        initSelection();
        openFirstSheetIfAny();
    }

    private void initData() {
        // lấy list dùng chung
        ObservableList<ProjectLink> projectData = ProjectStore.getProjects();

        // nếu muốn có vài mẫu demo khi chưa crawl gì:
        if (projectData.isEmpty()) {
            ProjectStore.addProject("Demo Project - Example Sheet",
                    "https://docs.google.com/spreadsheets/d/xxxxxxx/edit");
        }

        filteredProjects = new FilteredList<>(projectData, p -> true);
        projectListView.setItems(filteredProjects);
    }

    private void initFilter() {
        searchField.textProperty().addListener((obs, oldV, newV) -> {
            String keyword = (newV == null) ? "" : newV.toLowerCase().trim();

            filteredProjects.setPredicate(project -> {
                if (keyword.isEmpty()) return true;
                return project.getName().toLowerCase().contains(keyword);
            });
        });
    }

    private void initSelection() {
        projectListView.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldV, newV) -> {
                    if (newV != null) {
                        loadSheet(newV);
                    }
                });
    }

    private void openFirstSheetIfAny() {
        if (!filteredProjects.isEmpty()) {
            ProjectLink first = filteredProjects.get(0);
            projectListView.getSelectionModel().select(first);
            loadSheet(first);
        }
    }

    private void loadSheet(ProjectLink project) {
        if (project == null || project.getUrl() == null) return;
        WebEngine engine = sheetWebView.getEngine();
        engine.load(project.getUrl());
    }
}
