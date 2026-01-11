package interfaces.misc;

import java.io.File;

public interface ExerciseVideoViewController {
    void setVideoView(File file);

    void handleClose();

    void setListener(ExerciseController listener);
}
