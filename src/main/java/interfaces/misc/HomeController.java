package interfaces.misc;

import models.dto.Pack;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

public interface HomeController {
    void onAddDeck();

    void onLogOut();

    void setSelectedDeckId(int id);

    void onDeleteDeck();

    void onExercise();

    void onEditCards();

    void importDeck(String filePath) throws SQLException, ParserConfigurationException, IOException, ClassNotFoundException, SAXException;

    void exportDataToXML(String fileName);
}
