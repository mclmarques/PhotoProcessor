package com.mcldev.ui;

import com.jthemedetecor.OsThemeDetector;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/*
TODO:
- Fix warning regarding  SLF4J: Failed to load class "org.slf4j.impl.StaticLoggerBinder".

 */
public class MainUi extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        System.out.println("Checking FXML resource...");
        // This line is for debugging, it's not strictly needed for the fix
        var url = getClass().getResource("/ui/main-ui-view.fxml");
        System.out.println("FXML URL = " + url); // Debugging

        final OsThemeDetector detector = OsThemeDetector.getDetector();
        final boolean isDarkThemeUsed = detector.isDark();
        System.out.println("Darktheme status: " + isDarkThemeUsed);
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/main-ui-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}
