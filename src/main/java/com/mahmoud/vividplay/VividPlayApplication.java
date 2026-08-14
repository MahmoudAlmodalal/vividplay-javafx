package com.mahmoud.vividplay;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Application entry point for VividPlay.
 */
public final class VividPlayApplication extends Application {
    private static final double INITIAL_WIDTH = 1_080;
    private static final double INITIAL_HEIGHT = 720;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                VividPlayApplication.class.getResource("vividplay-view.fxml")
        );

        Scene scene = new Scene(loader.load(), INITIAL_WIDTH, INITIAL_HEIGHT);
        scene.getStylesheets().add(
                VividPlayApplication.class.getResource("styles.css").toExternalForm()
        );

        stage.setTitle("VividPlay — Media Player");
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
