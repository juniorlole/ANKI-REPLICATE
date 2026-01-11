package interfaces.editCards;

import java.util.ArrayList;

public interface AddMcqCardViewController {
    void setListener(AddMcqCardController listener);

    void refresh(ArrayList<String> options);

}
