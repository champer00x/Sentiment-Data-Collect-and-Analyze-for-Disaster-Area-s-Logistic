
package com.collector.UI;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ProjectStore {

    // Danh sách project sống xuyên suốt app
    private static final ObservableList<ProjectLink> PROJECTS =
            FXCollections.observableArrayList();

    public static ObservableList<ProjectLink> getProjects() {
        return PROJECTS;
    }

    public static void addProject(String name, String url) {
        PROJECTS.add(new ProjectLink(name, url));
    }
}
