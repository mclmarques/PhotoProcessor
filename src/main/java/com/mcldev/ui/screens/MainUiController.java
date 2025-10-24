package com.mcldev.ui.screens;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainUiController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
