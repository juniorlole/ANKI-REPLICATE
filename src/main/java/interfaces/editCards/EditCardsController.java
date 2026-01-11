package interfaces.editCards;

public interface EditCardsController {
    void onBack();

    void onAddCard();

    void onDeleteCard(int cardId);

    void onEditCard(int cardId);
}
