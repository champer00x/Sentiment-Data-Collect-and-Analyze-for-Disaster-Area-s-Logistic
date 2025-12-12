package com.app.util;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Utility class for file system operations.
 * Handles path resolution and file validation.
 */
public final class FileUtils {
    
    private FileUtils() {
        // Prevent instantiation
    }

    /**
     * Find the project root directory by looking for marker files.
     * Searches upward from current directory until finding python/, src/, and pom.xml
     */
    public static String findProjectRoot() {
        String userDir = System.getProperty("user.dir");
        File current = new File(userDir);
        
        while (current != null) {
            File pythonDir = new File(current, "python");
            File srcDir = new File(current, "src");
            File pomFile = new File(current, "pom.xml");
            
            if (pythonDir.exists() && srcDir.exists() && pomFile.exists()) {
                return current.getAbsolutePath();
            }
            current = current.getParentFile();
        }
        
        return userDir;
    }

    /**
     * Resolve a path relative to the project root.
     */
    public static String resolveProjectPath(String projectRoot, String... parts) {
        Path path = Paths.get(projectRoot, parts);
        return path.toString();
    }

    /**
     * Check if a file exists and is readable.
     */
    public static boolean isFileReadable(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return false;
        }
        File file = new File(filePath);
        return file.exists() && file.isFile() && file.canRead();
    }

    /**
     * Check if a directory exists.
     */
    public static boolean isDirectoryExists(String dirPath) {
        if (dirPath == null || dirPath.isBlank()) {
            return false;
        }
        File dir = new File(dirPath);
        return dir.exists() && dir.isDirectory();
    }

    /**
     * Get the parent directory of a file path.
     */
    public static String getParentDirectory(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return null;
        }
        File file = new File(filePath);
        return file.getParent();
    }

    /**
     * Ensure parent directory exists for a file path.
     */
    public static boolean ensureParentDirectoryExists(String filePath) {
        String parent = getParentDirectory(filePath);
        if (parent == null) {
            return true;
        }
        File parentDir = new File(parent);
        if (!parentDir.exists()) {
            return parentDir.mkdirs();
        }
        return true;
    }

    /**
     * Get file extension (without dot).
     */
    public static String getFileExtension(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return "";
        }
        int lastDot = filePath.lastIndexOf('.');
        if (lastDot > 0 && lastDot < filePath.length() - 1) {
            return filePath.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }

    /**
     * Check if a file has CSV extension.
     */
    public static boolean isCSVFile(String filePath) {
        return "csv".equalsIgnoreCase(getFileExtension(filePath));
    }

    /**
     * Escape a path string for use in Python code.
     */
    public static String escapeForPython(String path) {
        if (path == null) {
            return "";
        }
        return path.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
