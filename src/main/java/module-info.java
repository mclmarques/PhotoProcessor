module PhotoProcessor.main {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.jthemedetector;
    requires atlantafx.base;
    requires java.desktop;
    requires com.github.oshi;

    opens com.mcldev.ui;
    exports com.mcldev;
    opens com.mcldev.ui.screens;
    opens com.mcldev.ui.util;
}