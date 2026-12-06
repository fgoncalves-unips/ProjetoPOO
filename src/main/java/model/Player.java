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
     * The cards on the field count one more turn since their last mode change.
     */
    public void startNewTurn() {
        earnPoints(POINTS_PER_TURN);
        this.turnsPlayed++;
        this.boughtThisTurn = false;
        for (Card card : field) {
            if (card != null) {
                card.setTurnsSinceModeChange(card.getTurnsSinceModeChange() + 1);
            }
        }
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
     * @throws NotEnoughPointsException if the player does not have enough points
     */
    public void spendPoints(int amount) throws NotEnoughPointsException {
        if (amount < 0) {
            throw new IllegalArgumentException("The amount of points cannot be negative.");
        }
        if (this.points < amount) {
            throw new NotEnoughPointsException(name + " needs " + amount
                    + " points but only has " + points + ".");
        }
        this.points -= amount;
    }

    /**
     * Buys one card from the deck and puts it in the hand.
     * Only one card can be bought per turn and the cost depends on the difficulty.
     *
     * @param deck       deck to buy the card from
     * @param difficulty difficulty of the match (gives the cost)
     * @throws InvalidActionException   if the player already bought a card this turn or the deck is empty
     * @throws NotEnoughPointsException if the player does not have enough points to buy
     */
    public void draw(Deck deck, Difficulty difficulty) throws InvalidActionException, NotEnoughPointsException {
        if (boughtThisTurn) {
            throw new InvalidActionException("You can only buy one card per turn.");
        }
        if (deck == null || deck.size() == 0) {
            throw new InvalidActionException("There are no more cards in the deck.");
        }
        spendPoints(difficulty.getBuyCost());
        hand.add(deck.draw());
        this.boughtThisTurn = true;
    }

    /**
     * Puts a card from the hand in a free slot of the field, in the given mode.
     *
     * @param handIndex position of the card in the hand
     * @param slot      slot of the field (0 to 2)
     * @param mode      mode of the card (attack or defense)
     * @throws InvalidActionException if the card or the slot do not exist, or the slot is not free
     */
    public void playCardOnField(int handIndex, int slot, Mode mode) throws InvalidActionException {
        if (handIndex < 0 || handIndex >= hand.size()) {
            throw new InvalidActionException("There is no card in position " + handIndex + " of the hand.");
        }
        if (!isValidSlot(slot)) {
            throw new InvalidActionException("The slot " + slot + " does not exist.");
        }
        if (field[slot] != null) {
            throw new InvalidActionException("The slot " + slot + " already has a card.");
        }
        if (mode == null) {
            throw new InvalidActionException("You have to choose attack or defense.");
        }
        Card card = hand.remove(handIndex);
        card.setMode(mode);
        card.setTurnsSinceModeChange(0);
        field[slot] = card;
    }

    /**
     * Removes the card in the given slot of the field, after it is destroyed in a battle.
     *
     * @param slot slot of the field (0 to 2)
     * @throws InvalidActionException if the slot does not exist or is already empty
     */
    public void destroyCardOnField(int slot) throws InvalidActionException {
        if (!isValidSlot(slot)) {
            throw new InvalidActionException("The slot " + slot + " does not exist.");
        }
        if (field[slot] == null) {
            throw new InvalidActionException("There is no card in slot " + slot + ".");
        }
        field[slot] = null;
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

    // checks if the slot number exists in the field
    private boolean isValidSlot(int slot) {
        return slot >= 0 && slot < FIELD_SLOTS;
    }

    /**
     * Returns the name of the player.
     *
     * @return name of the player
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the player.
     *
     * @param name new name of the player
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the theme of the player's deck.
     *
     * @return theme of the player's deck
     */
    public Theme getDeckTheme() {
        return deckTheme;
    }

    /**
     * Sets the theme of the deck.
     *
     * @param deckTheme new theme of the deck
     */
    public void setDeckTheme(Theme deckTheme) {
        this.deckTheme = deckTheme;
    }

    /**
     * Returns the current life of the player.
     *
     * @return current life of the player
     */
    public int getLife() {
        return life;
    }

    /**
     * Sets the life of the player.
     *
     * @param life new life of the player
     */
    public void setLife(int life) {
        this.life = life;
    }

    /**
     * Returns the points of the player.
     *
     * @return points of the player
     */
    public int getPoints() {
        return points;
    }

    /**
     * Sets the points of the player.
     *
     * @param points new points of the player
     */
    public void setPoints(int points) {
        this.points = points;
    }

    /**
     * Returns the cards in the player's hand.
     *
     * @return cards in the player's hand
     */
    public List<Card> getHand() {
        return hand;
    }

    /**
     * Sets the hand of the player.
     *
     * @param hand new hand of the player
     */
    public void setHand(List<Card> hand) {
        this.hand = hand;
    }

    /**
     * Returns the cards in the field (empty slots are null).
     *
     * @return cards in the field (empty slots are null)
     */
    public Card[] getField() {
        return field;
    }

    /**
     * Sets the field of the player.
     *
     * @param field new field of the player
     */
    public void setField(Card[] field) {
        this.field = field;
    }

    /**
     * Returns the deck of the player.
     *
     * @return deck of the player
     */
    public Deck getDeck() {
        return deck;
    }

    /**
     * Sets the deck of the player.
     *
     * @param deck new deck of the player
     */
    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    /**
     * Returns the number of turns the player has played.
     *
     * @return number of turns the player has played
     */
    public int getTurnsPlayed() {
        return turnsPlayed;
    }

    /**
     * Sets the number of turns played.
     *
     * @param turnsPlayed number of turns played
     */
    public void setTurnsPlayed(int turnsPlayed) {
        this.turnsPlayed = turnsPlayed;
    }

    /**
     * Returns true if the player already bought a card this turn.
     *
     * @return true if the player already bought a card this turn
     */
    public boolean isBoughtThisTurn() {
        return boughtThisTurn;
    }

    /**
     * Sets whether the player bought a card this turn.
     *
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