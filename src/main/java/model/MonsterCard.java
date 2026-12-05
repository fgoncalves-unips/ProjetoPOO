package model;

/**
 * Card from the Monsters deck.
 */
public class MonsterCard extends Card {

    /**
     * Creates a monster card.
     *
     * @param name    name of the monster
     * @param attack  attack value
     * @param defense defense value
     */
    public MonsterCard(String name, int attack, int defense) {
        super(name, attack, defense, Theme.MONSTERS);
    }

    /**
     * @return description of the monster
     */
    @Override
    public String getSpecialDescription() {
        return "Monster " + getName() + ": a creature of the shadows that only wants to destroy.";
    }
}
