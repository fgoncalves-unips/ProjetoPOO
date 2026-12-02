package model;

/**
 * Card from the Heroes deck.
 */
public class HeroCard extends Card {

    /**
     * Creates a hero card.
     *
     * @param name    name of the hero
     * @param attack  attack value
     * @param defense defense value
     */
    public HeroCard(String name, int attack, int defense) {
        super(name, attack, defense, Theme.HEROES);
    }

    /**
     * @return description of the hero
     */
    @Override
    public String getSpecialDescription() {
        return "Hero " + getName() + ": fights to protect the kingdom with courage and honor.";
    }
}
