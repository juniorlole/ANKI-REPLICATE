package models;

import models.db.Database;
import models.db.dao.CardsDB;
import models.db.dao.PackPackTypeDB;
import models.db.dao.PacksDB;
import models.dto.Card;
import models.dto.Pack;
import models.dto.PackType;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.crypto.dsig.Transform;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Array;
import java.sql.SQLException;
import java.util.ArrayList;

public class PackXMLWriter {
    int userID;

    Database db;

    public PackXMLWriter(int userID, Database db){
        this.userID = userID;
        this.db = db;
    }

    public void exportDataToXML(String xmlFileName) throws ParserConfigurationException, SQLException, ClassNotFoundException, TransformerException, IOException {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

        Path exportFolder = Paths.get("exports");

        // Creating export folder if it doesn't exist
        Files.createDirectories(exportFolder);

        //creating the root element pack or deck
        Document document = documentBuilder.newDocument();
        Element rootElement = document.createElement("data");
        document.appendChild(rootElement);

        //retrieve packs data
        PacksDB packsDB = new PacksDB(db);
        ArrayList<Pack> packs = packsDB.getPacks(userID);
        for (Pack pack: packs) {
            Element packElement = document.createElement("pack");
            packElement.setAttribute("id", String.valueOf(pack.getId()));
            packElement.setAttribute("name", pack.getName());
            rootElement.appendChild(packElement);

            // retrieve cards data from pack
            CardsDB cardsDB = new CardsDB(db);
            ArrayList<Card> cards = cardsDB.getCards(pack.getId());
            for (Card card : cards){
                Element cardElement = document.createElement("card");
                cardElement.setAttribute("id", String.valueOf(card.getId()));
                cardElement.setAttribute("question", card.getQuestion());
                cardElement.setAttribute("answer", card.getResponse());
                cardElement.setAttribute("points", String.valueOf(card.getPoint()));
                packElement.appendChild(cardElement);

                //retrieve pack types of present pack
                PackPackTypeDB packPackTypeDB = new PackPackTypeDB(db);
                ArrayList<PackType> packTypes = packPackTypeDB.getPackTypes(pack.getId());
                for (PackType packType : packTypes) {
                    Element packTypeElement = document.createElement("packType");
                    packTypeElement.setAttribute("id", String.valueOf(packType.getId()));
                    packTypeElement.setAttribute("name", packType.getName());
                }
            }
            // write the XML content to a file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(document);
            StreamResult result = new StreamResult(new File(xmlFileName));
            transformer.transform(source,result);
        }
    }
    
}
