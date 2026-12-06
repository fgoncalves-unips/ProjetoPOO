package model;

/**
 * Card from the Monsters deck.
 */
public class MonsterCard extends Card {

    /**
     * Creates a monster card.
     *
     * @param name        name of the monster
     * @param attack      attack value
     * @param defense     defense value
     * @param description short text about the monster
     */
    public MonsterCard(String name, int attack, int defense, String description) {
        super(name, attack, defense, Theme.MONSTERS, description);
    }

    /**
     * The description of a monster starts with "Monstro" and its name.
     *
     * @return description of the monster
     */
    @Override
    public String getSpecialDescription() {
        return "Monstro " + getName() + " - " + getDescription();
    }
}
