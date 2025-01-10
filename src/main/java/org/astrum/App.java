package org.astrum;

import java.net.URL;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX App
 */
public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("Fxml/zaliv.fxml"));
        AppController controller = new AppController();
        controller.setPrimaryStage(primaryStage);
        URL stylesUrl = getClass().getResource("Styles/cupertino-dark.css");
        Application.setUserAgentStylesheet(stylesUrl.toString());
        primaryStage.setTitle("Zaliv");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    } 

    public static void main(String[] args) {
        launch();
    }

}