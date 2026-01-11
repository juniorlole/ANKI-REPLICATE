package interfaces.editCards;

public interface AddMcqCardController {
    void onBack();

    void onShowAddOptionUI();

    void onRemoveOption(int index);

    void onSubmit(String front);
}
