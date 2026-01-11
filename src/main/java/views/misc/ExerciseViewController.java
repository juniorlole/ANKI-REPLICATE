package views.misc;

import interfaces.misc.ExerciseController;
import interfaces.misc.KnowledgeLevel;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import models.dto.Card;
import models.dto.Choice;
import models.dto.MediaCard;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

// TODO mvc: make a controller (in the controllers package) for this view,
//  and move the logic there, as well as the db read operations.
public class ExerciseViewController implements interfaces.misc.ExerciseViewController {
    @FXML
    private Label X;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private ProgressIndicator knowledge;
    @FXML
    private Label correctAnswer;
    @FXML
    private Button caseA;
    @FXML
    private Button caseB;
    @FXML
    private Button caseC;
    @FXML
    private Button caseD;
    @FXML
    private VBox answerBox1;
    @FXML
    private Label deckName;
    @FXML
    private Label progressCount;
    @FXML
    private Label questionLabel;
    @FXML
    private Button replyNextBtn;
    @FXML
    private Label replyStat;
    @FXML
    private Button stopBtn;
    @FXML
    private Label optionA;
    @FXML
    private Label optionB;
    @FXML
    private Label optionC;
    @FXML
    private Label optionD;
    @FXML
    private ImageView imageView = new ImageView();
    @FXML
    private MediaView mediaView = new MediaView();

    private boolean isTouched = false;

    public void setDeckName(String name) {
        deckName.setText(name);
    }

    private ExerciseController listener;

    public void setListener(ExerciseController listener) {
        this.listener = listener;
    }


    private void setNextQuestion(String question, int idx, int total) {
        this.replyStat.setText("");
        this.progressCount.setText((idx + 1) + "/" + total);
        this.progressBar.setProgress((double) (idx + 1) / total);
        this.questionLabel.setText(question);
    }


    public void setNextTextQuestion(String question, int idx, int total) {
        setNextQuestion(question, idx, total);
        answerBox1.getChildren().add(new Label("This is an open question"));
        updateMcqLayoutVisibility(false);
    }

    public void setNextChoiceQuestion(String question, int idx, int total, ArrayList<Choice> choices) {
        setNextQuestion(question, idx, total);

        updateMcqLayoutVisibility(true);
        updateMcqOptionsText(choices);
        answerBox1.getChildren().add(new Label("This is an Multiple answer"));
        isTouched = false;
    }

    private void setImageView(File file) {
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        Image image = new Image(file.toURI().toString());
        imageView.setImage(image);
    }
    private String getMediaType(File media)  {
        try {
            Path filePath = media.toPath();
            String mimeType = Files.probeContentType(filePath);
            if (mimeType != null) {
                if (mimeType.startsWith("audio/")) {
                    return "Audio File";
                } else if (mimeType.startsWith("video/")) {
                    return "Video File";
                } else{
                    return "";
                }
            }
        }catch(Exception e){}
        return "";
    }
    private void setVideoView(File file) {
        Media media = new Media(file.toURI().toString());
        MediaPlayer mediaPlayer = new MediaPlayer(media);
        mediaView.setMediaPlayer(mediaPlayer);
    }



    private void updateMcqOptionsText(ArrayList<Choice> choices) {
        optionA.setText(choices.get(0).getChoiceText());
        optionB.setText(choices.get(1).getChoiceText());
        optionC.setText(choices.get(2).getChoiceText());
        optionD.setText(choices.get(3).getChoiceText());
    }

    private void updateMcqLayoutVisibility(boolean isVisible) {
        optionA.setVisible(isVisible);
        optionB.setVisible(isVisible);
        optionC.setVisible(isVisible);
        optionD.setVisible(isVisible);
        caseA.setVisible(isVisible);
        caseB.setVisible(isVisible);
        caseC.setVisible(isVisible);
        caseD.setVisible(isVisible);
        answerBox1.setVisible(!isVisible);
        correctAnswer.setVisible(!isVisible);
    }

    /**
     * Remove reply and show correct answer (e.g. text, multiple choice, ...)
     *
     * @param card Card of which to show the correct answer
     */
    public void setAnswer(Card card, boolean isLast) {
        this.answerBox1.getChildren().clear();

        Label answer = new Label();
        answer.setPrefHeight(601.0);
        answer.setPrefWidth(418.0);
        answer.setAlignment(Pos.TOP_LEFT);
        answer.setWrapText(true);

        // Show correct answer
        switch (card.getBackType()) {
            case TEXT:
                answer.setText(card.getResponse());
                this.answerBox1.getChildren().add(answer);
                break;
            case MULTIPLE_CHOICE:
                switch (listener.goodChoice()) {
                    case 0:
                        optionA.setTextFill(Color.GREEN);
                        break;
                    case 1:
                        optionB.setTextFill(Color.GREEN);
                        break;
                    case 2:
                        optionC.setTextFill(Color.GREEN);
                        break;
                    case 3:
                        optionD.setTextFill(Color.GREEN);
                        break;
                }
                break;
        }
        if(mediaView.getMediaPlayer()!=null){ mediaView.getMediaPlayer().pause();}
        imageView.setImage(null);
        mediaView.setMediaPlayer(null);
        if (!isLast) {
            // Change "Reply" button to "Next" button
            this.replyNextBtn.setText("Next");
            this.replyNextBtn.setOnAction(this::next);
        } else {
            // Change "Reply" button to "Finish" button
            this.replyNextBtn.setText("Finish");
            this.replyNextBtn.setStyle("-fx-background-color:#32a852;");
            this.replyNextBtn.setOnAction((e) -> listener.finish());

            // Disable stop button
            this.stopBtn.setDisable(true);
        }
    }

    @FXML
    private void reply(ActionEvent actionEvent) {
        listener.showAnswer();
        X.setText("");
    }

    /**
     * Updates the knowledge and displays the next question
     *
     * @param actionEvent
     */
    @FXML
    private void next(ActionEvent actionEvent) {
        // Show next question
        boolean loaded = listener.nextQuestion();
        // Only continue if next questions was loaded
        if (!loaded) return;
        answerBox1.getChildren().clear();
        // Change "Next" button to "Reply" button
        replyNextBtn.setText("Reply");
        replyNextBtn.setOnAction(this::reply);
    }

    /**
     * Returns to the main screen
     *
     * @param actionEvent
     */
    @FXML
    private void stop(ActionEvent actionEvent) {
        listener.stop();
    }

    public void showKnowledgeLevel(int points, KnowledgeLevel level) {
        this.knowledge.setProgress((double) (points) / 100.0);

        // Set message based on knowledge level
        switch (level) {
            case LOW:
                this.replyStat.setText("Wrong!");
                this.replyStat.setStyle("-fx-text-fill: red;");
                break;
            case INTERMEDIATE:
                this.replyStat.setText("Not Bad!");
                this.replyStat.setStyle("-fx-text-fill: orange;");
                break;
            case HIGH:
                this.replyStat.setText("Correct!");
                this.replyStat.setStyle("-fx-text-fill: green;");
                break;
        }

    }

    @FXML
    public void setMedia(String filename,String extension) {
        File file = new File("media/"+filename+'.'+extension);
        switch (extension) {
            case "png":
                setImageView(file);
                break;
            case "mp4":
                setVideoView(file);
                X.setText(getMediaType(file));
                break;
            case "mp3":
                setVideoView(file);
                X.setText(getMediaType(file));
                break;
        }
    }



    @FXML
    void wrong(ActionEvent event) {
        listener.indicateKnowledgeLevel(KnowledgeLevel.LOW);
    }

    @FXML
    void intermediate(ActionEvent event) {
        listener.indicateKnowledgeLevel(KnowledgeLevel.INTERMEDIATE);
    }

    @FXML
    void correct(ActionEvent event) {
        listener.indicateKnowledgeLevel(KnowledgeLevel.HIGH);
    }

    @FXML
    void enlighten(ActionEvent event) {
        // TODO: implement enlighten to draw a border around the answer
        Button button = (Button) event.getSource();
        String text = button.getText();
        if (!isTouched) {
            switch (text) {
                case "A":
                    optionA.setTextFill(Color.BLUE);
                    String choice = optionA.getText();
                    break;
                case "B":
                    optionB.setTextFill(Color.BLUE);
                    choice = optionB.getText();
                    break;
                case "C":
                    optionC.setTextFill(Color.BLUE);
                    choice = optionC.getText();
                    break;
                case "D":
                    optionD.setTextFill(Color.BLUE);
                    choice = optionD.getText();
                    break;
            }
            isTouched = true;
        }
    }
    @FXML
    public void handleExpandMedia() {
        if (imageView.getImage() != null) {
            listener.showImageView();
        }
        if (mediaView.getMediaPlayer() != null) {
            listener.showVideoView();
        }
    }
}
