package models.db.interfaces;

import models.dto.Card;

import java.sql.SQLException;
import java.util.ArrayList;

public interface CardsDBInterface {

    int addCard(int front_type, int back_type, int pack_id, int point, String front, String back) throws SQLException, ClassNotFoundException;

    ArrayList<Card> getCards(int pack_id) throws SQLException, ClassNotFoundException;

    boolean deleteCard(int id) throws SQLException, ClassNotFoundException;


    boolean updateCard(int id, int front_type, int back_type, int pack_id, int l_point, String front, String back) throws SQLException, ClassNotFoundException;

    int getKnowledgeCard(int user_id, int packet_id, int card_id) throws SQLException, ClassNotFoundException;

    void setCardKnowledge(int user_id, int packet_id, int card_id, int knowledge_point) throws SQLException, ClassNotFoundException;
}
