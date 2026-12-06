package model;

import java.util.Objects;

/**
 * Base class for all the cards in the game.
 * Keeps what heroes and monsters have in common: name, attack, defense,
 * theme, mode, the turns since the last mode change and a short description.
 */
public abstract class Card {

    private String name;
    private int attack;
    private int defense;
    private Theme theme;
    private Mode mode;
    private int turnsSinceModeChange;
    private String description;

    /**
     * Creates a card. It starts in attack mode.
     *
     * @param name        name of the card
     * @param attack      attack value (ATK)
     * @param defense     defense value (DEF)
     * @param theme       theme of the deck the card belongs to
     * @param description short text about the card, shown in the interface
     */
    public Card(String name, int attack, int defense, Theme theme, String description) {
        this.name = name;
        this.attack = attack;
        this.defense = defense;
        this.theme = theme;
        this.description = description;
        this.mode = Mode.ATTACK;
        this.turnsSinceModeChange = 0;
    }

    /**
     * Returns the value the card uses in a battle.
     * In attack mode it is the attack and in defense mode it is the defense.
     *
     * @return attack or defense, depending on the mode
     */
    public int currentValue() {
        if (mode == Mode.ATTACK) {
            return attack;
        }
        return defense;
    }

    /**
     * Calculates the power of the card in a battle: current value times the dice result.
     * Example: a card with 6 of attack in attack mode and a 4 on the dice has 24 of power.
     *
     * @param diceResult result of the dice (1 to 6)
     * @return power of the card
     */
    public int calculatePower(int diceResult) {
        return currentValue() * diceResult;
    }

    /**
     * Checks if the card can change its mode (attack/defense) with the given difficulty.
     * Easy: always. Normal: only after 2 turns since the last change. Hard: never.
     *
     * @param difficulty difficulty of the match
     * @return true if the mode can be changed
     */
    public boolean canChangeMode(Difficulty difficulty) {
        if (difficulty == Difficulty.EASY) {
            return true;
        }
        if (difficulty == Difficulty.NORMAL) {
            return turnsSinceModeChange >= 2;
        }
        return false;
    }

    /**
     * Returns the special description of the card.
     * Each type of card has its own description.
     *
     * @return special description
     */
    public abstract String getSpecialDescription();

    /**
     * Returns the name of the card.
     *
     * @return name of the card
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the card.
     *
     * @param name new name of the card
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the attack value.
     *
     * @return attack value
     */
    public int getAttack() {
        return attack;
    }

    /**
     * Sets the attack value.
     *
     * @param attack new attack value
     */
    public void setAttack(int attack) {
        this.attack = attack;
    }

    /**
     * Returns the defense value.
     *
     * @return defense value
     */
    public int getDefense() {
        return defense;
    }

    /**
     * Sets the defense value.
     *
     * @param defense new defense value
     */
    public void setDefense(int defense) {
        this.defense = defense;
    }

    /**
     * Returns the theme of the card.
     *
     * @return theme of the card
     */
    public Theme getTheme() {
        return theme;
    }

    /**
     * Sets the theme of the card.
     *
     * @param theme new theme of the card
     */
    public void setTheme(Theme theme) {
        this.theme = theme;
    }

    /**
     * Returns the current mode of the card.
     *
     * @return current mode of the card
     */
    public Mode getMode() {
        return mode;
    }

    /**
     * Sets the mode of the card.
     *
     * @param mode new mode of the card
     */
    public void setMode(Mode mode) {
        this.mode = mode;
    }

    /**
     * Returns the turns since the last mode change.
     *
     * @return turns since the last mode change
     */
    public int getTurnsSinceModeChange() {
        return turnsSinceModeChange;
    }

    /**
     * Sets the turns since the last mode change.
     *
     * @param turnsSinceModeChange turns since the last mode change
     */
    public void setTurnsSinceModeChange(int turnsSinceModeChange) {
        this.turnsSinceModeChange = turnsSinceModeChange;
    }

    /**
     * Returns the short description of the card.
     *
     * @return short description of the card
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the card.
     *
     * @param description new description of the card
     */
    public void setDescription(String description) {
        this.description = description;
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
