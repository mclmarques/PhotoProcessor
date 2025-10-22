module PhotoProcessor.main {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.mcldev.ui;
    exports com.mcldev;
}