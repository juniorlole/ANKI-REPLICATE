package models;

public class GlobalState {
    // singleton pattern
    private static GlobalState instance;

    private int currentPackId;
    private int currentCardId = -1;

    private GlobalState() {
    }

    public static GlobalState getInstance() {
        if (instance == null) {
            instance = new GlobalState();
        }
        return instance;
    }

    public int getCurrentPackId() {
        return currentPackId;
    }

    public void setCurrentPackId(int currentPackId) {
        this.currentPackId = currentPackId;
    }

    public int getCurrentCardId() {
        return currentCardId;
    }

    public void setCurrentCardId(int c) {
        this.currentCardId = c;
    }
}
