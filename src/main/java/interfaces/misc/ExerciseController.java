package interfaces.misc;

public interface ExerciseController {
    boolean nextQuestion();

    void stop();

    void finish();

    void showAnswer();

    void indicateKnowledgeLevel(KnowledgeLevel level);

    int goodChoice();
    void closeImageView();
    void closeVideoView();
    void showImageView();
    void showVideoView();
}
