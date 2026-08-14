package com.mahmoud.vividplay;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.DragEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.List;

/**
 * Coordinates media playback and the VividPlay controls.
 */
public final class VividPlayController {
    private MediaPlayer mediaPlayer;
    private Media media;
    private File currentFile;

    @FXML
    private MediaView mediaView;
    @FXML
    private VBox emptyState;
    @FXML
    private Slider seekSlider;
    @FXML
    private Slider volumeSlider;
    @FXML
    private Button playButton;
    @FXML
    private Button muteButton;
    @FXML
    private Label currentTimeLabel;
    @FXML
    private Label totalTimeLabel;
    @FXML
    private Label statusLabel;

    @FXML
    private void initialize() {
        volumeSlider.setValue(80);
        volumeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(newValue.doubleValue() / 100);
            }
        });
        resetTimeline();
    }

    @FXML
    private void handleOpenFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a media file");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Video files", "*.mp4", "*.m4v", "*.mov", "*.mkv", "*.webm", "*.avi"),
                new FileChooser.ExtensionFilter("Audio files", "*.mp3", "*.wav", "*.m4a", "*.aac"),
                new FileChooser.ExtensionFilter("All files", "*.*")
        );

        Stage stage = (Stage) mediaView.getScene().getWindow();
        File selectedFile = chooser.showOpenDialog(stage);
        if (selectedFile != null) {
            loadMedia(selectedFile);
        }
    }

    @FXML
    private void handleTogglePlay() {
        if (mediaPlayer == null) {
            showStatus("Open a media file to start playback.");
            return;
        }

        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
            playButton.setText("Play");
        } else {
            mediaPlayer.play();
            playButton.setText("Pause");
        }
    }

    @FXML
    private void handleStop() {
        if (mediaPlayer == null) {
            return;
        }

        mediaPlayer.stop();
        seekSlider.setValue(0);
        currentTimeLabel.setText("00:00");
        playButton.setText("Play");
        showStatus(currentFile == null ? "Ready" : currentFile.getName());
    }

    @FXML
    private void handleSeekReleased() {
        if (mediaPlayer != null && seekSlider.getMax() > 0) {
            mediaPlayer.seek(Duration.seconds(seekSlider.getValue()));
        }
    }

    @FXML
    private void handleToggleMute() {
        if (mediaPlayer == null) {
            return;
        }

        mediaPlayer.setMute(!mediaPlayer.isMute());
        muteButton.setText(mediaPlayer.isMute() ? "Unmute" : "Mute");
    }

    @FXML
    private void handleFullscreen() {
        Stage stage = (Stage) mediaView.getScene().getWindow();
        stage.setFullScreen(!stage.isFullScreen());
    }

    @FXML
    private void handleAbout() {
        Alert about = new Alert(Alert.AlertType.INFORMATION);
        about.setTitle("About VividPlay");
        about.setHeaderText("VividPlay — Media Player");
        about.setContentText("A focused JavaFX media player with a clean, distraction-free interface.");
        about.showAndWait();
    }

    @FXML
    private void handleDragOver(DragEvent event) {
        if (event.getDragboard().hasFiles()) {
            event.acceptTransferModes(javafx.scene.input.TransferMode.COPY);
        }
        event.consume();
    }

    @FXML
    private void handleDragDropped(DragEvent event) {
        List<File> files = event.getDragboard().getFiles();
        if (!files.isEmpty()) {
            loadMedia(files.get(0));
            event.setDropCompleted(true);
        } else {
            event.setDropCompleted(false);
        }
        event.consume();
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.SPACE) {
            handleTogglePlay();
            event.consume();
        } else if (event.getCode() == KeyCode.F11) {
            handleFullscreen();
            event.consume();
        } else if (event.isShortcutDown() && event.getCode() == KeyCode.O) {
            handleOpenFile();
            event.consume();
        }
    }

    private void loadMedia(File file) {
        disposeCurrentPlayer();
        currentFile = file;
        media = new Media(file.toURI().toString());
        mediaPlayer = new MediaPlayer(media);
        mediaView.setMediaPlayer(mediaPlayer);
        mediaPlayer.setVolume(volumeSlider.getValue() / 100);
        mediaPlayer.setOnReady(() -> {
            Duration duration = media.getDuration();
            seekSlider.setMax(Math.max(duration.toSeconds(), 0));
            totalTimeLabel.setText(formatTime(duration));
            mediaView.setVisible(true);
            emptyState.setVisible(false);
            emptyState.setManaged(false);
            playButton.setText("Pause");
            showStatus(file.getName());
        });
        mediaPlayer.currentTimeProperty().addListener((observable, oldTime, newTime) -> {
            if (!seekSlider.isValueChanging()) {
                seekSlider.setValue(newTime.toSeconds());
            }
            currentTimeLabel.setText(formatTime(newTime));
        });
        mediaPlayer.setOnEndOfMedia(() -> {
            playButton.setText("Play");
            mediaPlayer.seek(Duration.ZERO);
        });
        mediaPlayer.setOnError(() -> showStatus("Unable to play this media file."));
        mediaPlayer.play();
    }

    private void disposeCurrentPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }
    }

    private void resetTimeline() {
        seekSlider.setMin(0);
        seekSlider.setMax(0);
        seekSlider.setValue(0);
        currentTimeLabel.setText("00:00");
        totalTimeLabel.setText("00:00");
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
    }

    private String formatTime(Duration duration) {
        if (duration == null || duration.isUnknown()) {
            return "00:00";
        }

        int totalSeconds = Math.max(0, (int) Math.floor(duration.toSeconds()));
        int hours = totalSeconds / 3_600;
        int minutes = (totalSeconds % 3_600) / 60;
        int seconds = totalSeconds % 60;
        return hours > 0
                ? String.format("%02d:%02d:%02d", hours, minutes, seconds)
                : String.format("%02d:%02d", minutes, seconds);
    }
}
