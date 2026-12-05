package model;

/**
 * Theme of a player's deck.
 */
public enum Theme {

    /** Deck of hero cards. */
    HEROES("Heroes"),

    /** Deck of monster cards. */
    MONSTERS("Monsters");

    private final String displayName;

    /**
     * @param displayName name shown in the interface
     */
    Theme(String displayName) {
        this.displayName = displayName;
    }

    /**
     * @return name shown in the interface
     */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
