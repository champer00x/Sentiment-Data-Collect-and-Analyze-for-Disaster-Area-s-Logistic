package com.collector.UI;

import com.collector.domain.EventBus;
import com.collector.domain.EventType;
import com.app.util.FileUtils;


import javafx.stage.Window;
import java.io.File;
import java.util.function.Supplier;

public class AnalysisController {

    private String currentInputFile;
    private final Supplier<Window> windowSupplier;

    public AnalysisController(Supplier<Window> windowSupplier) {
        this.windowSupplier = windowSupplier;
    }

    public File browseInputFile() {
        Window window = windowSupplier.get();
        File file = UIHelper.showOpenCSVDialog(window, "Select Input CSV File");
        if (file != null) {
            setInputFile(file.getAbsolutePath());
        }
        return file;
    }

    public void setInputFile(String path) {
        if (path == null || path.trim().isEmpty()) {
            return;
        }
        this.currentInputFile = path;
        EventBus.getInstance().publish(EventType.INPUT_FILE_SELECTED, path);
    }

    public String getInputFile() {
        return currentInputFile;
    }

    public String validateInput() {
        if (currentInputFile == null || currentInputFile.trim().isEmpty()) {
            return "Please select an input file!";
        }
        if (!FileUtils.isFileReadable(currentInputFile)) {
            return "Input file not found or not readable!";
        }
        return null;
    }
}
