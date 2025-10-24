package com.mcldev.ui.screens;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.TilePane;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import com.mcldev.ui.screens.MainUi;


import java.io.File;
public class MainUiController {
    //Left panel components
    @FXML
    private ComboBox<?> ScriptsComboBox; // Generic for now. TODO: Define type
    @FXML
    private Button addScriptBtn;
    @FXML
    private Button manageScriptsBtn;
    @FXML
    private TextArea scriptDescriptionTextArea;
    @FXML
    private Button outputFolderBtn;
    @FXML
    private Button faultFolderBtn;
    @FXML
    private TextArea SystemDescriptionTextArea;
    @FXML
    private Button themeBtn;
    @FXML
    private Button settingsBtn;

    // Right panel components
    @FXML
    private ScrollPane mediaScrollPane;
    @FXML
    private TilePane mediaTilePane;
    @FXML
    private Button startStopBtn;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private ProgressIndicator ProgressIndicator;

    //MainUi link
    private MainUi mainApp;

    /**
     * Method used to pass the reference of the MainApp to the controller, to update certain parameters from the MainUi based on  user input
     * @param mainApp: reference to mainApp
     */
    public void setMainApp(MainUi mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private void handleAddScriptBtn(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Script file");

        Stage stage = (Stage) addScriptBtn.getScene().getWindow();

        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            // TODO: Load script logic
        }    }

    @FXML
    private void handleOutputFolderBtn(ActionEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Output folder selection");

        Stage stage = (Stage) outputFolderBtn.getScene().getWindow();

        File selectedDirectory = directoryChooser.showDialog(stage);

        if (selectedDirectory != null) {
            // TODO: save output folder

        }
    }


    @FXML
    private void handleFaultFolderBtn(ActionEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Fault folder selection");

        Stage stage = (Stage) faultFolderBtn.getScene().getWindow();

        File selectedDirectory = directoryChooser.showDialog(stage);

        if (selectedDirectory != null) {
            // TODO: save faut folder
        }
    }

    @FXML
    private void handleThemeBtn(ActionEvent event){
        if (mainApp != null) {
            mainApp.setDarkTheme(!mainApp.isDarkTheme()); // Invert current theme
        } else {
            System.err.println("Fault switching theme. The reference to he mainApp is null");
        }
    }
}
