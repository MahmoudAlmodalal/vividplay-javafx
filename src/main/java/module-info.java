module com.mahmoud.vividplay {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    opens com.mahmoud.vividplay to javafx.fxml;
    exports com.mahmoud.vividplay;
}
