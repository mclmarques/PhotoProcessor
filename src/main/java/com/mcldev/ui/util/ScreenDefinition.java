package com.mcldev.ui.util;

/**
 * Defines all views (screens and pop-ups) in the application,
 * including the path to the FXML and the default title.
 * * FXML paths are ABSOLUTE from the root of the classpath
 */
public enum ScreenDefinition {
    // Main Screen
    MAIN_SCREEN("/ui/main-ui-view.fxml"),

    // Pop-ups
    ERR_IMPORTING_MEDIA("/ui/ErrImportingMediaPopup.fxml"),
    SCRIPT_MANAGEMENT("/ui/ScriptManagementPopup.fxml");

    private final String fxmlFile;

    ScreenDefinition(String fxmlFile) {
        this.fxmlFile = fxmlFile;
    }

    public String getFxmlFile() {
        return fxmlFile;
    }
}
