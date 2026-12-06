package model;

/**
 * Difficulty levels of the game.
 * The level is the same for both players and changes the cost of buying a card.
 */
public enum Difficulty {

    /** Cards cost 5 points. */
    EASY("Easy", 5),

    /** Cards cost 10 points. */
    NORMAL("Normal", 10),

    /** Cards cost 15 points. */
    HARD("Hard", 15);

    private final String displayName;
    private final int buyCost;

    /**
     * Creates a difficulty level with its name and the cost of buying a card.
     *
     * @param displayName name shown in the interface
     * @param buyCost     points needed to buy a card
     */
    Difficulty(String displayName, int buyCost) {
        this.displayName = displayName;
        this.buyCost = buyCost;
    }

    /**
     * Returns the name shown in the interface.
     *
     * @return name shown in the interface
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the points needed to buy a card.
     *
     * @return points needed to buy a card
     */
    public int getBuyCost() {
        return buyCost;
    }

    @Override
    public String toString() {
        return displayName + " (" + buyCost + " pts)";
    }
}
