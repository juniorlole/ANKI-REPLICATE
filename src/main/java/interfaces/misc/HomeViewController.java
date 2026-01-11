package interfaces.misc;

import models.dto.Pack;

import java.util.ArrayList;

public interface HomeViewController {
    void setListener(HomeController listener);

    void setPacks(ArrayList<Pack> packs);

    void setupView(String username);

    void refreshView();
}
