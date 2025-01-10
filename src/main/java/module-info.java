module org.astrum {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.astrum to javafx.fxml;
    exports org.astrum;
}
