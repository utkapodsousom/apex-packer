package org.astrum;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
    private CheckBox fxModeCheck;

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
    void saveUploadMode(ActionEvent event) {
        config.toggleUploadMode();
    }

    @FXML
    void runMain(MouseEvent event) {
        final String URL_STRING = "http://localhost:3000/api/v1/landings";
        final String CONTENT_TYPE = "application/json";
        final String ACCEPT = "application/json";
        final String API_KEY = "blabla69420fizzbuzzyourmomdiznuts";
        int numRequests = 5;

        File directory = new File(config.getWorkingDirectoryPath());
        if (directory.exists() && directory.isDirectory()) {
            fxOutputField.clear();
            File[] innerDirectories = directory.listFiles();

            for (File landFolder : innerDirectories) { 
                if (landFolder.isDirectory()) {
                    Folder currentFolder = new Folder(landFolder.getAbsolutePath());
                    String folderName = capitalizeWords(currentFolder.getName());
                    String entryName = EntryStringGenerator.getEntryName(config, currentFolder.getFolderName());
                    String url = EntryStringGenerator.getUrl(currentFolder.getName(), config);
                    fxOutputField.appendText(entryName + "\n");
                    fxOutputField.appendText(url + "\n");
                    fxOutputField.appendText( "\n");
                    System.out.println(entryName);
                    System.out.println(url);
                }
            }

            Packer.zipMultipleDirectories(config.getWorkingDirectoryPath());

            if (config.isUploadMode()) {
                List<CompletableFuture<Void>> futures = new ArrayList<>();
                
                ExecutorService executor = Executors.newSingleThreadExecutor();

                innerDirectories = directory.listFiles();
                for (File file : innerDirectories) {
                    if (file.isFile() && file.getName().contains(".zip")) {
                        try {
                            String base64string = Encoder.encode(file.getAbsolutePath());
                            String fileName = file.getName().trim();
                            fileName = capitalizeWords(fileName);
                            String urlEntry = EntryStringGenerator.getUrl(file.getName().trim().split(".")[0], config);
                            String jsonInputString = String.format("{\"name\": \"%s\", \"landing_type\": \"%s\", \"archive\": \"%s\", \"url\": \"%s\"}", fileName, "external", base64string, urlEntry);
    
                            CompletableFuture<Void> firstFuture = CompletableFuture.runAsync(() -> {
                                try {
                                    HttpURLConnection connection = Connection.makePostRequest(URL_STRING, CONTENT_TYPE, ACCEPT, API_KEY, jsonInputString);
                                    int responseCode = connection.getResponseCode();
                                    if (responseCode >= 200 && responseCode < 300) {
                                        System.out.println("Request successful, status: " + responseCode);
                                    } else if (responseCode == 422){
                                        System.out.println("Landing name or folder already exists. Incrementing version");
                                        config.incrementVersion();
                                        connection = Connection.makePostRequest(URL_STRING, CONTENT_TYPE, ACCEPT, API_KEY, jsonInputString);
                                    } else {
                                        System.out.println("POST request failed. Response code: " + responseCode);
                                    }
                                    connection.disconnect();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }, executor);
                
                            futures.add(firstFuture);


                            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).get();

                            executor.shutdown();
                        } catch (Exception e) {
                            System.err.println(e.getMessage());
                        }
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
        fxModeCheck.setSelected(config.isUploadMode());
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