package model;

/**
 * Mode of a card on the field.
 * In attack mode the card uses its ATK and in defense mode it uses its DEF.
 */
public enum Mode {

    /** The card can attack and its value is the attack. */
    ATTACK("Attack"),

    /** The card cannot attack and its value is the defense. */
    DEFENSE("Defense");

    private final String displayName;

    /**
     * Creates a card mode with the name shown in the interface.
     *
     * @param displayName name shown in the interface
     */
    Mode(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the name shown in the interface.
     *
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
