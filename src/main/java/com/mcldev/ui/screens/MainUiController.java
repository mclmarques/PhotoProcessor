package com.mcldev.ui.screens;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.TilePane;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import com.mcldev.engine.ThunderService;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MainUiController {

    // Left panel components
    @FXML
    private ComboBox<?> ScriptsComboBox;
    @FXML
    private Button addScriptBtn;
    @FXML
    private Button manageScriptsBtn;
    @FXML
    private TextArea scriptDescriptionTextArea;
    @FXML
    private Button loadImageBtn;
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

    // MainUi link
    private MainUi mainApp;

    // Engine and State
    private ThunderService thunderService;
    private List<File> currentLoadedFiles = new ArrayList<>();
    private File outputFolder;
    private String currentScriptContent;

    public void initialize() {
        thunderService = new ThunderService();
        thunderService.initialize();

        // Hide progress indicators by default
        progressBar.setVisible(false);
        ProgressIndicator.setVisible(false);
    }

    public void setMainApp(MainUi mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private void handleAddScriptBtn(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Lua Script File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Lua Scripts", "*.lua", "*.txt"));

        Stage stage = (Stage) addScriptBtn.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            try {
                currentScriptContent = Files.readString(selectedFile.toPath());
                scriptDescriptionTextArea.setText(currentScriptContent);
                checkReadyToStart();
            } catch (IOException e) {
                System.err.println("Failed to read script file: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleLoadImageBtn(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Image Files (Select Multiple)");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

        Stage stage = (Stage) loadImageBtn.getScene().getWindow();
        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(stage);

        if (selectedFiles != null && !selectedFiles.isEmpty()) {
            currentLoadedFiles = new ArrayList<>(selectedFiles);

            // Display lightweight thumbnails in UI
            mediaTilePane.getChildren().clear();
            for (File file : currentLoadedFiles) {
                // Downsample to 100x100 thumbnails for fast, lightweight rendering
                Image thumb = new Image(file.toURI().toString(), 100, 100, true, true);
                ImageView imageView = new ImageView(thumb);
                imageView.setFitWidth(100);
                imageView.setFitHeight(100);
                imageView.setPreserveRatio(true);
                mediaTilePane.getChildren().add(imageView);
            }

            SystemDescriptionTextArea.setText("Loaded " + currentLoadedFiles.size() + " image(s) ready for batch processing.");
            checkReadyToStart();
        }
    }

    @FXML
    private void handleOutputFolderBtn(ActionEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Output folder selection");
        Stage stage = (Stage) outputFolderBtn.getScene().getWindow();
        File selectedDirectory = directoryChooser.showDialog(stage);
        if (selectedDirectory != null) {
            outputFolder = selectedDirectory;
            outputFolderBtn.setText("Output: " + outputFolder.getName());
            SystemDescriptionTextArea.setText("Output folder selected:\n" + outputFolder.getAbsolutePath());
        }
    }

    @FXML
    private void handleStartBtn(ActionEvent event) {
        if (currentLoadedFiles.isEmpty() || currentScriptContent == null || currentScriptContent.isEmpty()) {
            return;
        }

        // Auto-default output folder if not yet selected by user
        if (outputFolder == null) {
            File firstInput = currentLoadedFiles.get(0);
            File parentDir = firstInput.getParentFile();
            outputFolder = new File(parentDir != null ? parentDir : new File("."), "processed_output");
            outputFolder.mkdirs();
            outputFolderBtn.setText("Output: " + outputFolder.getName());
        }

        startStopBtn.setDisable(true);
        progressBar.setVisible(true);
        progressBar.setProgress(-1); // Indeterminate during processing
        ProgressIndicator.setVisible(true);
        ProgressIndicator.setProgress(-1);

        final File targetOutputFolder = outputFolder;
        SystemDescriptionTextArea.setText("Processing batch of " + currentLoadedFiles.size() + " images with Thunder engine...\nDestination: " + targetOutputFolder.getAbsolutePath());

        CompletableFuture.supplyAsync(() -> {
            // Load full-resolution images for the engine
            List<Image> inputImages = new ArrayList<>(currentLoadedFiles.size());
            for (File file : currentLoadedFiles) {
                inputImages.add(new Image(file.toURI().toString()));
            }

            // Dispatch the full batch simultaneously to Thunder
            List<Image> processedImages = thunderService.executeScriptOnBatch(inputImages, currentScriptContent);

            // Save all processed images directly to destination disk folder
            if (processedImages != null && !processedImages.isEmpty()) {
                saveImagesToDisk(processedImages, currentLoadedFiles, targetOutputFolder);
            }

            return processedImages;
        }).thenAccept(processedImages -> {
            Platform.runLater(() -> {
                progressBar.setVisible(false);
                ProgressIndicator.setVisible(false);
                startStopBtn.setDisable(false);

                if (processedImages != null && !processedImages.isEmpty()) {
                    SystemDescriptionTextArea.setText(
                        "Successfully processed all " + processedImages.size() + " images!\n" +
                        "Saved to:\n" + targetOutputFolder.getAbsolutePath()
                    );

                    // Show all processed images in the UI
                    mediaTilePane.getChildren().clear();
                    for (Image img : processedImages) {
                        ImageView resultView = new ImageView(img);
                        resultView.setFitWidth(100);
                        resultView.setFitHeight(100);
                        resultView.setPreserveRatio(true);
                        mediaTilePane.getChildren().add(resultView);
                    }
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Image batch processing failed.", ButtonType.OK);
                    alert.showAndWait();
                }
            });
        }).exceptionally(ex -> {
            Platform.runLater(() -> {
                progressBar.setVisible(false);
                ProgressIndicator.setVisible(false);
                startStopBtn.setDisable(false);
                SystemDescriptionTextArea.setText("Execution error: " + ex.getMessage());
                System.err.println("Execution failed: " + ex.getMessage());
            });
            return null;
        });
    }

    private void saveImagesToDisk(List<Image> processedImages, List<File> originalFiles, File destFolder) {
        if (!destFolder.exists()) {
            destFolder.mkdirs();
        }

        for (int i = 0; i < processedImages.size(); i++) {
            Image fxImage = processedImages.get(i);
            File originalFile = (i < originalFiles.size()) ? originalFiles.get(i) : null;
            String originalName = (originalFile != null) ? originalFile.getName() : ("image_" + (i + 1) + ".png");

            String baseName;
            int dotIdx = originalName.lastIndexOf('.');
            if (dotIdx > 0) {
                baseName = originalName.substring(0, dotIdx);
            } else {
                baseName = originalName;
            }

            File outFile = new File(destFolder, "processed_" + baseName + ".png");
            writeFxImageToFile(fxImage, outFile);
        }
    }

    private void writeFxImageToFile(Image fxImage, File targetFile) {
        int width = (int) fxImage.getWidth();
        int height = (int) fxImage.getHeight();
        BufferedImage bImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = fxImage.getPixelReader();
        if (reader != null) {
            int[] buffer = new int[width * height];
            reader.getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), buffer, 0, width);
            bImage.setRGB(0, 0, width, height, buffer, 0, width);
            try {
                ImageIO.write(bImage, "png", targetFile);
            } catch (IOException e) {
                System.err.println("Failed to write image " + targetFile.getName() + ": " + e.getMessage());
            }
        }
    }

    private void checkReadyToStart() {
        if (!currentLoadedFiles.isEmpty() && currentScriptContent != null && !currentScriptContent.isEmpty()) {
            startStopBtn.setDisable(false);
        } else {
            startStopBtn.setDisable(true);
        }
    }

    @FXML
    private void handleFaultFolderBtn(ActionEvent event) {
        // Disabled for MVP
    }

    @FXML
    private void handleThemeBtn(ActionEvent event) {
        if (mainApp != null) {
            mainApp.setDarkTheme(!mainApp.isDarkTheme());
        } else {
            System.err.println("Fault switching theme. The reference to he mainApp is null");
        }
    }

    // Shutdown hook for when the app closes
    public void shutdown() {
        if (thunderService != null) {
            thunderService.shutdown();
        }
    }
}
