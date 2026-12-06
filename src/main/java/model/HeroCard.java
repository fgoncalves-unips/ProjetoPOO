package model;

/**
 * Card from the Heroes deck.
 */
public class HeroCard extends Card {

    /**
     * Creates a hero card.
     *
     * @param name        name of the hero
     * @param attack      attack value
     * @param defense     defense value
     * @param description short text about the hero
     */
    public HeroCard(String name, int attack, int defense, String description) {
        super(name, attack, defense, Theme.HEROES, description);
    }

    /**
     * The description of a hero starts with "Herói" and its name.
     *
     * @return description of the hero
     */
    @Override
    public String getSpecialDescription() {
        return "Herói " + getName() + " - " + getDescription();
    }
}
