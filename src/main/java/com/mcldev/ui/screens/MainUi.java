package com.mcldev.ui.screens;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import com.jthemedetecor.OsThemeDetector;
import com.mcldev.ui.util.ScreenDefinition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;

//TODO: Fix theme switching. As of now the background stays white
public class MainUi extends Application {
    private boolean darkTheme = false;
    @Override
    public void start(Stage stage) throws IOException {
        // Debugging lines (optional)
        System.out.println("Checking FXML resource...");
        var url = getClass().getResource("/ui/main-ui-view.fxml");
        System.out.println("FXML URL = " + url);

        // Set theme based on system preference
        final OsThemeDetector detector = OsThemeDetector.getDetector();
        darkTheme = detector.isDark();
        if (darkTheme) {
            Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        } else {
            Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        }
        System.out.println("Dark theme status: " + darkTheme);

        // Load the main UI
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/main-ui-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1052, 624);
        //Pass MainApp reference to controller
        MainUiController controller = fxmlLoader.getController();
        controller.setMainApp(this);
        stage.setTitle("Photo Processor");
        stage.setScene(scene);
        stage.show();
    }

    private void showPopup(ScreenDefinition screenDef) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(screenDef.getFxmlFile()));

        // Load the popup content
        VBox popupRoot = fxmlLoader.load();

        // Create a dialog for the popup (better practice than creating a new Stage)
        javafx.scene.control.Dialog<VBox> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Popup Window"); // Set your desired title here
        dialog.getDialogPane().setContent(popupRoot);
        dialog.getDialogPane().setPrefSize(300, 200); // Set preferred size

        // Add OK and Cancel buttons (optional)
        javafx.scene.control.ButtonType okButton = javafx.scene.control.ButtonType.OK;
        javafx.scene.control.ButtonType cancelButton = javafx.scene.control.ButtonType.CANCEL;
        dialog.getDialogPane().getButtonTypes().add(okButton);
        dialog.getDialogPane().getButtonTypes().add(cancelButton);

        // Show the dialog and wait for response
        dialog.showAndWait();
    }

    public boolean isDarkTheme() {
        return darkTheme;
    }

    public void setDarkTheme(boolean darkTheme) {
        this.darkTheme = darkTheme;
        if (darkTheme) {
            Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        } else {
            Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        }
    }
}