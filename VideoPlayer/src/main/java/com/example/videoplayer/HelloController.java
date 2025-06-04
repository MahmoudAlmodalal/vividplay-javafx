package com.example.videoplayer;

import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Slider;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaPlayer.Status;
import javafx.scene.media.MediaView;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;

public class HelloController {

    MediaPlayer mediaPlayer;

    Media media ;

    String path;

    @FXML
    MenuItem openFile;
    @FXML
    MediaView mediaView;

    @FXML
    Button playBtn;

    @FXML
    Slider volumeSlider;

    @FXML
    Slider seekSlider ;

    @FXML
    private void OpenFileMethod() {

        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(null);
        path = file.toURI().toString();
        if(path != null){
            media = new Media(path);
            mediaPlayer = new MediaPlayer(media);
            mediaView.setMediaPlayer(mediaPlayer);
            mediaPlayer.play();
            onVolumeBar();
            onSeekBar(); ;
        }
    }

    public void onPause() {
        Status s = mediaPlayer.getStatus();
        if(s == Status.PLAYING){
            mediaPlayer.pause();
            playBtn.setText("Play");
        }
        else{
            mediaPlayer.play();
            playBtn.setText("Pause");
        }
    }

    public void onSeekBar() {
        mediaPlayer.setOnReady(() -> {
            Duration d = media.getDuration();
            seekSlider.setMax(d.toSeconds());
        });
        mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (!seekSlider.isValueChanging()) {
                seekSlider.setValue(newTime.toSeconds());
            }
        });
        seekSlider.setOnMouseDragged(e ->{
            mediaPlayer.seek(Duration.seconds(seekSlider.getValue()));
        });
        seekSlider.setOnMousePressed(e ->{
            mediaPlayer.seek(Duration.seconds(seekSlider.getValue()));
        });
    }

    public void onVolumeBar() {
        volumeSlider.setValue(mediaPlayer.getVolume() * 100);
        volumeSlider.valueProperty().addListener(new InvalidationListener() {
            @Override
            public void invalidated(Observable observable) {
                mediaPlayer.setVolume(volumeSlider.getValue() / 100);

            }
        });
    }
}