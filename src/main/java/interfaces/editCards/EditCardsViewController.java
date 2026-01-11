package interfaces.editCards;

import models.dto.Pack;

public interface EditCardsViewController {
    void setListener(EditCardsController listener);

    void setupView(Pack pack);

    void refresh(Pack pack);
}
