package model;

import java.util.ArrayList;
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
     * Creates the deck of the Heroes theme with its 5 hero cards.
     *
     * @return new deck of heroes
     */
    public static Deck createHeroDeck() {
        // TODO: implement
        return null;
    }

    /**
     * Creates the deck of the Monsters theme with its 5 monster cards.
     *
     * @return new deck of monsters
     */
    public static Deck createMonsterDeck() {
        // TODO: implement
        return null;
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
     * @return cards in the deck
     */
    public List<Card> getCards() {
        return cards;
    }

    /**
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