package interfaces.misc;

import java.io.File;

public interface ExerciseImageViewController {

    void setImageView(File file);
    
    void setListener(ExerciseController listener);
}
