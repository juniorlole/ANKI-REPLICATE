package views.misc;

import interfaces.misc.ExerciseController;
import javafx.fxml.FXML;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;

import java.io.File;

public class ExerciseVideoViewController implements interfaces.misc.ExerciseVideoViewController {

    @FXML
    private MediaView mediaView;

    private ExerciseController listener;

    public void setListener(ExerciseController listener) {
        this.listener = listener;
    }

    public void setVideoView(File file) {
        MediaPlayer mediaPlayer = new MediaPlayer(new Media(file.toURI().toString()));
        mediaView.setMediaPlayer(mediaPlayer);

    }

    public void handleReset() {
        if (mediaView.getMediaPlayer() != null) {
            mediaView.getMediaPlayer().seek(Duration.seconds(0.0));
        }
    }

    public void handlePause() {
        if (mediaView.getMediaPlayer() != null) {
            mediaView.getMediaPlayer().pause();
        }
    }

    public void handlePlay() {
        if (mediaView.getMediaPlayer() != null) {
            mediaView.getMediaPlayer().play();
        }
    }

    public void handleClose() {
        listener.closeVideoView();
    }
}
