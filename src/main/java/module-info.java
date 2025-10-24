module PhotoProcessor.main {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.jthemedetector;
    requires atlantafx.base;

    opens com.mcldev.ui;
    exports com.mcldev;
    opens com.mcldev.ui.screens;
}