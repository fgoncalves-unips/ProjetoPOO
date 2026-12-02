package model;

import java.util.Objects;

/**
 * Base class for all the cards in the game.
 * Keeps what heroes and monsters have in common: name, attack, defense,
 * theme, mode and the turns since the last mode change.
 */
public abstract class Card {

    private String name;
    private int attack;
    private int defense;
    private Theme theme;
    private Mode mode;
    private int turnsSinceModeChange;

    /**
     * Creates a card. It starts in attack mode.
     *
     * @param name    name of the card
     * @param attack  attack value (ATK)
     * @param defense defense value (DEF)
     * @param theme   theme of the deck the card belongs to
     */
    public Card(String name, int attack, int defense, Theme theme) {
        this.name = name;
        this.attack = attack;
        this.defense = defense;
        this.theme = theme;
        this.mode = Mode.ATTACK;
        this.turnsSinceModeChange = 0;
    }

    /**
     * Returns the special description of the card.
     * Each type of card has its own description.
     *
     * @return special description
     */
    public abstract String getSpecialDescription();

    /**
     * @return name of the card
     */
    public String getName() {
        return name;
    }

    /**
     * @param name new name of the card
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return attack value
     */
    public int getAttack() {
        return attack;
    }

    /**
     * @param attack new attack value
     */
    public void setAttack(int attack) {
        this.attack = attack;
    }

    /**
     * @return defense value
     */
    public int getDefense() {
        return defense;
    }

    /**
     * @param defense new defense value
     */
    public void setDefense(int defense) {
        this.defense = defense;
    }

    /**
     * @return theme of the card
     */
    public Theme getTheme() {
        return theme;
    }

    /**
     * @param theme new theme of the card
     */
    public void setTheme(Theme theme) {
        this.theme = theme;
    }

    /**
     * @return current mode of the card
     */
    public Mode getMode() {
        return mode;
    }

    /**
     * @param mode new mode of the card
     */
    public void setMode(Mode mode) {
        this.mode = mode;
    }

    /**
     * @return turns since the last mode change
     */
    public int getTurnsSinceModeChange() {
        return turnsSinceModeChange;
    }

    /**
     * @param turnsSinceModeChange turns since the last mode change
     */
    public void setTurnsSinceModeChange(int turnsSinceModeChange) {
        this.turnsSinceModeChange = turnsSinceModeChange;
    }

    /**
     * Two cards are equal if they are of the same type and have the same name and theme.
     * The mode is not used because it changes during the game.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Card other = (Card) o;
        return Objects.equals(name, other.name) && theme == other.theme;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, theme);
    }

    @Override
    public String toString() {
        return name + " [ATK " + attack + " / DEF " + defense + "] - " + mode;
    }
}
