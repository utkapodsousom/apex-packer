package org.astrum;

import java.io.File;
import java.net.URL;
import java.text.Normalizer;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

public class AppController {
    private Stage primaryStage;

    private AppConfig config;

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private TextField fxBrandField;

    @FXML
    private Button fxChooseDirBtn;

    @FXML
    private TextField fxDirPathField;

    @FXML
    private CheckBox fxFormCheck;

    @FXML
    private TextField fxGeoField;

    @FXML
    private TextField fxMarkField;

    @FXML
    private TextArea fxOutputField;

    @FXML
    private TextField fxSiteField;

    @FXML
    private Button fxStartBtn;
    
    @FXML
    void saveBrand(ActionEvent event) {
        config.setOfferName(fxBrandField.getText().trim());
        fxMarkField.requestFocus();
    }

    @FXML
    void saveGeo(ActionEvent event) {
        config.setGeo(fxGeoField.getText().trim());
        fxBrandField.requestFocus();
    }

    @FXML
    void saveMark(ActionEvent event) {
        config.setMark(fxMarkField.getText().trim());
        fxSiteField.requestFocus();
    }

    @FXML
    void saveSite(ActionEvent event) {
        config.setSiteName(fxSiteField.getText().trim());
        fxFormCheck.requestFocus();
    }

    @FXML
    void saveWorkingDirPath(ActionEvent event) {
        config.setWorkingDirectoryPath(fxDirPathField.getText().trim());
        fxGeoField.requestFocus();
    }

    @FXML
    void runMain(MouseEvent event) {
        File directory = new File(config.getWorkingDirectoryPath());
        if (directory.exists() && directory.isDirectory()) {
            fxOutputField.clear();
            File[] innerDirectories = directory.listFiles();

            for (File landFolder : innerDirectories) { 
                if (landFolder.isDirectory()) {
                    Folder currentFolder = new Folder(landFolder.getAbsolutePath());
                    String folderName = capitalizeWords(currentFolder.getName());
                    String entryName = getEntryName(folderName, config); // 4187
                    String url = getUrl(currentFolder.getName(), config, 1);
                    fxOutputField.appendText(entryName + "\n");
                    fxOutputField.appendText(url + "\n");
                    fxOutputField.appendText( "\n");
                    System.out.println(entryName);
                    System.out.println(url);
                }
            }

            Packer.zipMultipleDirectories(config.getWorkingDirectoryPath());

            innerDirectories = directory.listFiles();
            for (File file : innerDirectories) {
                if (file.isFile() && file.getName().contains(".zip")) {
                    try {
                        String base64string = Encoder.encode(file.getAbsolutePath());
                        String jsonInputString = String.format("{\"name\": \"%s\", \"landing_type\": \"%s\", \"archive\": \"%s\"}", "java test name", "external", "blablatest");
                        Connection.sendPostRequest(jsonInputString);
                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                    }
                }
            }
        } else {
            System.out.println("No such folder");
        }
    }

    @FXML
    void selectDirectory(MouseEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select working directory");
        File selectedDirectory = directoryChooser.showDialog(primaryStage);
        if (selectedDirectory != null) {
            fxDirPathField.setText(selectedDirectory.getAbsolutePath());
            config.setWorkingDirectoryPath(selectedDirectory.getAbsolutePath());
        }
    }

    @FXML
    void setInitialState() {
        fxFormCheck.setSelected(config.isForm());
    }

    @FXML
    void setLandType(ActionEvent event) {
        config.setForm(fxFormCheck.isSelected());
    }

    @FXML
    void initialize() {
        this.config = new AppConfig();
    }

    public static String capitalizeWords(String str) {
        String words[] = str.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                sb
                    .append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1)).append(" ");
            } 
        }

        return sb.toString().trim();
    }

    public static String getEntryName(String dirName, AppConfig config) {
        String entryName = String.format("[%s] %s %s| %s - %s | (%s) | WA",
                config.getGeo(),
                config.getOfferName(),
                !config.getMark().isEmpty() ? "|" + config.getMark() : "",
                config.getSiteName(),
                dirName.trim(),
                config.isForm() ? "Form" : "Offer");

        return entryName;
    }

    public static String getUrl(String dirName, AppConfig config, int version) {
        String normalizedCelebName = Normalizer.normalize(dirName, Normalizer.Form.NFD);
        String noLatinScript = normalizedCelebName.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").trim();
        String[] words = noLatinScript.split(" ");
        String modifiedName = words[words.length - 1];

        String url = String.format("land-%s-%s-%s-%s-%s-v%d",
                config.getOfferName().replace(" ", ""),
                config.getGeo(),
                config.getSiteName().replace(" ", ""),
                modifiedName.toString(),
                config.isForm() ? "form" : "nf",
                config.getVersion());

        return url.toLowerCase();
    }

    public void saveConfiguration() {
        config.setWorkingDirectoryPath(fxDirPathField.getText().trim());
        config.setOfferName(fxBrandField.getText().trim());
        config.setGeo(fxGeoField.getText().trim());
        config.setMark(fxMarkField.getText().trim());
        config.setSiteName(fxSiteField.getText().trim());
        config.setSiteName(fxSiteField.getText().trim());
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
}