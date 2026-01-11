package views.misc;


import interfaces.misc.ExerciseController;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;

public class ExerciseImageViewController implements interfaces.misc.ExerciseImageViewController {
    @FXML
    private ImageView imageView;

    private ExerciseController listener;

    public void setListener(ExerciseController listener) {
        this.listener = listener;
    }

    public void setImageView(File file) {
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        Image image = new Image(file.toURI().toString());
        imageView.setImage(image);
    }

    public void handleClose() {
        listener.closeImageView();
    }
}