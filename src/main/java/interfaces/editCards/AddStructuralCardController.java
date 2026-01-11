package interfaces.editCards;

public interface AddStructuralCardController {
    void onCancel();

    void onAddCard(String front, String back);

    void handleImportMedia();
}
