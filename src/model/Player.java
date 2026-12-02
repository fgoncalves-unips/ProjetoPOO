package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Player in a match.
 * Keeps the life, points, hand, field (3 slots) and deck of the player.
 */
public class Player {

    /** Life each player starts the match with. */
    public static final int STARTING_LIFE = 100;

    /** Number of slots in the field of each player. */
    public static final int FIELD_SLOTS = 3;

    /** Points the player gets at the start of each turn. */
    public static final int POINTS_PER_TURN = 5;

    private String name;
    private Theme deckTheme;
    private int life;
    private int points;
    private List<Card> hand;
    private Card[] field;
    private Deck deck;
    private int turnsPlayed;
    private boolean boughtThisTurn;

    /**
     * Creates a player with 100 life, 0 points and an empty hand and field.
     *
     * @param name      name of the player
     * @param deckTheme theme of the deck (Heroes or Monsters)
     * @param deck      deck of the player
     */
    public Player(String name, Theme deckTheme, Deck deck) {
        this.name = name;
        this.deckTheme = deckTheme;
        this.deck = deck;
        this.life = STARTING_LIFE;
        this.points = 0;
        this.hand = new ArrayList<>();
        this.field = new Card[FIELD_SLOTS];
        this.turnsPlayed = 0;
        this.boughtThisTurn = false;
    }

    /**
     * Starts a new turn for the player.
     * The player gets 5 points, the turn counter goes up and the player can buy again.
     */
    public void startNewTurn() {
        earnPoints(POINTS_PER_TURN);
        this.turnsPlayed++;
        this.boughtThisTurn = false;
    }

    /**
     * Adds points to the player.
     * Used at the start of each turn (+5) and after a successful attack (+20).
     *
     * @param amount points to add
     */
    public void earnPoints(int amount) {
        if (amount > 0) {
            this.points += amount;
        }
    }

    /**
     * Spends points of the player, when buying a card or using a reroll.
     * The points are only spent if the player has enough of them.
     *
     * @param amount points to spend
     * @return true if the player had enough points and they were spent
     */
    public boolean spendPoints(int amount) {
        if (amount < 0 || this.points < amount) {
            return false;
        }
        this.points -= amount;
        return true;
    }

    /**
     * Buys one card from the deck and puts it in the hand.
     * Only one card can be bought per turn and the cost depends on the difficulty.
     *
     * @param deck       deck to buy the card from
     * @param difficulty difficulty of the match (gives the cost)
     * @return true if the card was bought
     */
    public boolean draw(Deck deck, Difficulty difficulty) {
        // TODO: implement
        return false;
    }

    /**
     * Puts a card from the hand in a free slot of the field, in the given mode.
     *
     * @param handIndex position of the card in the hand
     * @param slot      slot of the field (0 to 2)
     * @param mode      mode of the card (attack or defense)
     * @return true if the card was put in the field
     */
    public boolean playCardOnField(int handIndex, int slot, Mode mode) {
        // TODO: implement
        return false;
    }

    /**
     * Removes the card in the given slot of the field, after it is destroyed in a battle.
     *
     * @param slot slot of the field (0 to 2)
     */
    public void destroyCardOnField(int slot) {
        // TODO: implement
    }

    /**
     * Calculates the final score of the player: remaining life plus points.
     * Example: 100 life and 42 points give 142.
     *
     * @return final score
     */
    public int calculateFinalScore() {
        return Math.max(0, this.life) + this.points;
    }

    /**
     * @return name of the player
     */
    public String getName() {
        return name;
    }

    /**
     * @param name new name of the player
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return theme of the player's deck
     */
    public Theme getDeckTheme() {
        return deckTheme;
    }

    /**
     * @param deckTheme new theme of the deck
     */
    public void setDeckTheme(Theme deckTheme) {
        this.deckTheme = deckTheme;
    }

    /**
     * @return current life of the player
     */
    public int getLife() {
        return life;
    }

    /**
     * @param life new life of the player
     */
    public void setLife(int life) {
        this.life = life;
    }

    /**
     * @return points of the player
     */
    public int getPoints() {
        return points;
    }

    /**
     * @param points new points of the player
     */
    public void setPoints(int points) {
        this.points = points;
    }

    /**
     * @return cards in the player's hand
     */
    public List<Card> getHand() {
        return hand;
    }

    /**
     * @param hand new hand of the player
     */
    public void setHand(List<Card> hand) {
        this.hand = hand;
    }

    /**
     * @return cards in the field (empty slots are null)
     */
    public Card[] getField() {
        return field;
    }

    /**
     * @param field new field of the player
     */
    public void setField(Card[] field) {
        this.field = field;
    }

    /**
     * @return deck of the player
     */
    public Deck getDeck() {
        return deck;
    }

    /**
     * @param deck new deck of the player
     */
    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    /**
     * @return number of turns the player has played
     */
    public int getTurnsPlayed() {
        return turnsPlayed;
    }

    /**
     * @param turnsPlayed number of turns played
     */
    public void setTurnsPlayed(int turnsPlayed) {
        this.turnsPlayed = turnsPlayed;
    }

    /**
     * @return true if the player already bought a card this turn
     */
    public boolean isBoughtThisTurn() {
        return boughtThisTurn;
    }

    /**
     * @param boughtThisTurn true if the player bought a card this turn
     */
    public void setBoughtThisTurn(boolean boughtThisTurn) {
        this.boughtThisTurn = boughtThisTurn;
    }

    @Override
    public String toString() {
        return name + " (" + deckTheme + ") - Life: " + life + ", Points: " + points;
    }
}