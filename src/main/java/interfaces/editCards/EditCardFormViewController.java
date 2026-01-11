package interfaces.editCards;

public interface EditCardFormViewController {
    void setListener(EditCardFormController listener);

    void setupView(String question, String response);
}
