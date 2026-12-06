package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Deck of a player, with the cards that can still be bought.
 */
public class Deck {

    private List<Card> cards;

    /**
     * Creates an empty deck.
     */
    public Deck() {
        this.cards = new ArrayList<>();
    }

    /**
     * Creates a deck with the given cards.
     * The list is copied, so changing the original list does not change the deck.
     *
     * @param cards cards the deck starts with
     */
    public Deck(List<Card> cards) {
        this.cards = new ArrayList<>(cards);
    }

    /**
     * Creates the deck of the Heroes theme with its 5 hero cards, already shuffled.
     *
     * @return new deck of heroes
     */
    public static Deck createHeroDeck() {
        List<Card> list = new ArrayList<>();
        list.add(new HeroCard("Sir Daniel", 6, 4, "Esqueceu a outra espada em casa"));
        list.add(new HeroCard("Abdelram", 5, 5, "O emissário divino"));
        list.add(new HeroCard("Fernarwen", 7, 2, "Um tiro, uma morte"));
        list.add(new HeroCard("Peritcho", 4, 7, "O dealer real"));
        list.add(new HeroCard("Sakalazaringoshe", 5, 3, "O grande mago"));

        Deck deck = new Deck(list);
        Collections.shuffle(deck.cards);
        return deck;
    }

    /**
     * Creates the deck of the Monsters theme with its 5 monster cards, already shuffled.
     *
     * @return new deck of monsters
     */
    public static Deck createMonsterDeck() {
        List<Card> list = new ArrayList<>();
        list.add(new MonsterCard("Benji The Third", 7, 3, "O terceiro príncipe"));
        list.add(new MonsterCard("Herrawton", 6, 4, "A espada fantasma"));
        list.add(new MonsterCard("Demon Lord Mint", 3, 8, "Cospe menta tóxica"));
        list.add(new MonsterCard("Diognell", 5, 3, "Vai aparecer no teu pesadelo"));
        list.add(new MonsterCard("John Skelly", 4, 4, "Primo do John Pork"));

        Deck deck = new Deck(list);
        Collections.shuffle(deck.cards);
        return deck;
    }

    /**
     * Takes the next card out of the deck, when the player buys a card.
     *
     * @return card taken from the deck, or null if the deck is empty
     */
    public Card draw() {
        if (cards.isEmpty()) {
            return null;
        }
        return cards.remove(0);
    }

    /**
     * Returns how many cards are left in the deck.
     *
     * @return number of cards left
     */
    public int size() {
        return cards.size();
    }

    /**
     * Returns the cards in the deck.
     *
     * @return cards in the deck
     */
    public List<Card> getCards() {
        return cards;
    }

    /**
     * Sets the cards of the deck.
     *
     * @param cards new cards of the deck
     */
    public void setCards(List<Card> cards) {
        this.cards = cards;
    }

    @Override
    public String toString() {
        return "Deck (" + cards.size() + " cards)";
    }
}