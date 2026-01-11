package models;

import javafx.scene.paint.Color;
import models.db.Database;
import models.db.dao.*;
import models.db.interfaces.CardsDBInterface;
import models.db.interfaces.ChoicesDBInterface;
import models.db.interfaces.MediaDBInterface;
import models.db.interfaces.PacksDBInterface;
import models.dto.Choice;
import models.dto.PackType;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * This class read a XML file containing packs and import them into the database
 * SEE THE FORM OF THE FILE IN THE DIRECTORY test/DummyFiles
 */
public class PackXMLReader {
    int userID;
    Database db;

    public PackXMLReader(int userID, Database db) {
        this.userID = userID;
        this.db = db;
    }

    /**
     * Read packs from XML files
     *
     * @param filename the name of the file
     * @throws ParserConfigurationException
     * @throws IOException
     * @throws SAXException
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public void readPack(String filename) throws ParserConfigurationException, IOException, SAXException, SQLException, ClassNotFoundException {
        File file = new File(filename);
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        Document doc = dBuilder.parse(file);
        doc.getDocumentElement().normalize();


        CardsDB.PackTypesDBInterface packTypesDB = new PackTypesDB(db);
        PacksDBInterface packsDB = new PacksDB(db);
        CardsDBInterface cardsDB = new CardsDB(db);
        ChoicesDBInterface choicesDB = new ChoicesDB(db);
        MediaDBInterface mediaDB = new MediaDB(db);
        // We get the packs
        NodeList packs = doc.getElementsByTagName("deck");
        for (int packNb = 0; packNb < packs.getLength(); packNb++) {
            // We get the pack name
            Element pack = (Element) packs.item(packNb);
            String packName = pack.getAttribute("name");

            // We get now the categories
            NodeList categoryList = doc.getElementsByTagName("category");
            ArrayList<PackType> categories = new ArrayList<>();
            for (int i = 0; i < categoryList.getLength(); i++) {
                Element category = (Element) categoryList.item(i);
                categories.add(packTypesDB.addPackType(category.getTextContent()));
            }

            // We add a new pack in the database, and we get its id
            int packID = packsDB.addPack(packName, userID, categories);

            // We get the cards
            NodeList cardList = doc.getElementsByTagName("card");
            for (int i = 0; i < cardList.getLength(); i++) {
                Element cardElement = (Element) cardList.item(i);
                int points = Integer.parseInt(cardElement.getAttribute("points"));
                NodeList questionList = cardElement.getElementsByTagName("question");
                Element question = (Element) questionList.item(0);
                String type = question.getAttribute("type");
                int cardType;
                switch (type) {
                    case "multiple-choice":
                        cardType = 1;
                        break;
                    case "text":
                        cardType = 0;
                        break;
                    case "media":
                        cardType = 2;
                        break;
                    default:
                        throw new IllegalArgumentException();
                }
                String front = question.getElementsByTagName("text").item(0).getTextContent();
                String back = "";
                //We get the choices if it is a multiple choice question
                if (cardType == 1) {
                    ArrayList<Choice> choices = new ArrayList<>();
                    NodeList choiceList = question.getElementsByTagName("choice");
                    for (int j = 0; j < choiceList.getLength(); j++) {
                        Element choice = (Element) choiceList.item(j);
                        boolean isCorrect = Boolean.parseBoolean(choice.getAttribute("iscorrect"));
                        String choiceName = choice.getTextContent();
                        choices.add(new Choice(-1, choiceName, isCorrect));
                        if (isCorrect)
                            back = choiceName;
                    }
                    int cardID = cardsDB.addCard(cardType, cardType, packID, points, front, back);
                    choicesDB.addChoices(cardID, choices);

                } else if (cardType == 2){
                    // The case it is a media question
                    Element nameElement = (Element) question.getElementsByTagName("name").item(0);
                    String UUID = nameElement.getTextContent();
                    String extension = nameElement.getAttribute("extension");
                    back = question.getElementsByTagName("answer").item(0).getTextContent();
                    int cardID = cardsDB.addCard(cardType,cardType,packID,points,front,back);
                    mediaDB.addMediaFile(cardID,UUID,extension);
                }
                else{
                    back = question.getElementsByTagName("answer").item(0).getTextContent();
                    cardsDB.addCard(cardType, cardType, packID, points, front, back);
                }
            }
        }
    }
}


