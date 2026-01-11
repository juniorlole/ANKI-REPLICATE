package models.dto;

/**
 * user contains its id in the user table of the database. it contains its name, the pack set it is associated with.
 * specifically user contains a method called filter which filters the set of packs according to a category passed in parameter
 */
public class User {
    private final int id;
    private final String name;

    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}