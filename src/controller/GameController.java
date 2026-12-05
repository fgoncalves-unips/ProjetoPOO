package controller;

import model.Card;
import model.Deck;
import model.Dice;
import model.Difficulty;
import model.InvalidActionException;
import model.Mode;
import model.NotEnoughPointsException;
import model.Player;
import model.Theme;

import java.util.ArrayList;
import java.util.List;

/**
 * Controls a match between two players.
 * Starts the game, runs the battle phase of each turn, resolves the combats,
 * applies rerolls and keeps the history of scores to know the maximum score.
 */
public class GameController {

    /** Points the attacker gets when it destroys the defending card. */
    public static final int POINTS_PER_VICTORY = 20;

    /** Points needed to roll the dice again. */
    public static final int REROLL_COST = 30;

    private Player player1;
    private Player player2;
    private Dice dice;
    private Difficulty difficulty;
    private List<Integer> scoreHistory;

    /**
     * Creates the controller of a match.
     *
     * @param player1    first player (starts the game)
     * @param player2    second player
     * @param difficulty difficulty of the match, the same for both players
     */
    public GameController(Player player1, Player player2, Difficulty difficulty) {
        if (player1 == null || player2 == null) {
            throw new IllegalArgumentException("The match needs two players.");
        }
        if (difficulty == null) {
            
            difficulty = Difficulty.EASY;

           // throw new IllegalArgumentException("You have to choose a difficulty.");
        }
        this.player1 = player1;
        this.player2 = player2;
        this.difficulty = difficulty;
        this.dice = new Dice();
        this.scoreHistory = new ArrayList<>();
    }

    /**
     * Starts a new game.
     * Both players go back to 100 life and 0 points, with an empty hand and field
     * and a new shuffled deck. Then the first turn of player 1 starts.
     * The score history is kept, so the maximum score stays between games.
     */
    public void startGame() {
        resetPlayer(player1);
        resetPlayer(player2);
        player1.startNewTurn();
    }

    /**
     * Runs the battle phase of the current player's turn and then starts the turn of the opponent.
     * Each card of the current player in attack mode attacks once: first the card in the same slot
     * of the opponent, or another card if that slot is empty, or the opponent directly if the
     * opponent's field is empty.
     * Attacks are not allowed in the first turn and, in hard mode, only in even turns.
     * If a player loses all the life, the game ends and the final scores are saved.
     *
     * @param current  player whose turn is ending
     * @param opponent the other player
     * @throws InvalidActionException if the players are not the ones of this match, or the game is already over
     */
    public void executeTurn(Player current, Player opponent) throws InvalidActionException {
        if (!isPlayerOfMatch(current) || !isPlayerOfMatch(opponent) || current == opponent) {
            throw new InvalidActionException("These players are not part of this match.");
        }
        if (isGameOver()) {
            throw new InvalidActionException("The game is already over.");
        }

        if (canAttack(current)) {
            Card[] field = current.getField();
            for (int slot = 0; slot < field.length; slot++) {
                Card attacker = field[slot];
                if (attacker != null && attacker.getMode() == Mode.ATTACK) {
                    resolveCombat(attacker, chooseDefender(opponent, slot));
                    if (isGameOver()) {
                        saveScores();
                        return;
                    }
                }
            }
        }

        opponent.startNewTurn();
    }

    /**
     * Resolves a combat between two cards. Each card rolls the dice and the power is
     * the current value times the dice result.
     * Attacker wins: the defender is destroyed, its owner loses life equal to its value if it was
     * in attack mode, and the attacker's owner gets 20 points.
     * Defender wins: the attacker is destroyed and its owner loses life equal to its value.
     * Tie: both cards are destroyed.
     * If there is no defender, the opponent loses life equal to the attacker's power.
     *
     * @param attacker card that attacks (must be on the field)
     * @param defender card that defends, or null if the opponent has no cards on the field
     * @throws InvalidActionException if the attacker is not on the field of a player
     */
    public void resolveCombat(Card attacker, Card defender) throws InvalidActionException {
        Player attackerOwner = findOwner(attacker);
        if (attackerOwner == null) {
            throw new InvalidActionException("The attacking card is not on the field.");
        }
        Player defenderOwner = getOpponent(attackerOwner);

        int attackPower = attacker.calculatePower(dice.roll());

        if (defender == null) {
            loseLife(defenderOwner, attackPower);
            return;
        }
        if (findOwner(defender) != defenderOwner) {
            throw new InvalidActionException("The defending card is not on the opponent's field.");
        }

        int defensePower = defender.calculatePower(dice.roll());

        if (attackPower > defensePower) {
            defenderOwner.destroyCardOnField(findSlot(defenderOwner, defender));
            if (defender.getMode() == Mode.ATTACK) {
                loseLife(defenderOwner, defender.currentValue());
            }
            attackerOwner.earnPoints(POINTS_PER_VICTORY);
        } else if (defensePower > attackPower) {
            attackerOwner.destroyCardOnField(findSlot(attackerOwner, attacker));
            loseLife(attackerOwner, attacker.currentValue());
        } else {
            defenderOwner.destroyCardOnField(findSlot(defenderOwner, defender));
            attackerOwner.destroyCardOnField(findSlot(attackerOwner, attacker));
        }
    }

    /**
     * Lets a player roll the dice again, paying 30 points.
     *
     * @param player player that wants the reroll
     * @return new result of the dice (1 to 6)
     * @throws NotEnoughPointsException if the player has less than 30 points
     */
    public int applyReroll(Player player) throws NotEnoughPointsException {
        // TODO: implement
        // idea: spend REROLL_COST com o player.spendPoints (it already throws the exception)
        // depois da roll do dice again, ainda precisas decidir se a view pergunta antes ou depois do combate
        return 0;
    }

    /**
     * Returns the highest final score saved in the history of games.
     *
     * @return maximum score, or 0 if no game has ended yet
     */
    public int getMaxScore() {
        // TODO: implement
        // go through scoreHistory and return the highest value (0 if the list is empty)
        return 0;
    }

    /**
     * @return true if one of the players has no life left
     */
    public boolean isGameOver() {
        // TODO: implement
        // the game ends when one of the players has no life left
        return false;
    }

    /**
     * @return the player that won the game, or null if the game is not over
     */
    public Player getWinner() {
        // TODO: implement
        // the winner is the player that still has life when the game is over
        return null;
    }

    // checks if the player can attack in this turn, depending on the difficulty
    private boolean canAttack(Player player) {
        int turn = player.getTurnsPlayed();
        if (turn <= 1) {
            return false;
        }
        if (difficulty == Difficulty.HARD) {
            return turn % 2 == 0;
        }
        return true;
    }

    // card in the same slot, or the first card of the field, or null if the field is empty
    private Card chooseDefender(Player opponent, int slot) {
        Card[] field = opponent.getField();
        if (field[slot] != null) {
            return field[slot];
        }
        for (Card card : field) {
            if (card != null) {
                return card;
            }
        }
        return null;
    }

    // finds the player that has the card on the field
    private Player findOwner(Card card) {
        if (card == null) {
            return null;
        }
        if (findSlot(player1, card) != -1) {
            return player1;
        }
        if (findSlot(player2, card) != -1) {
            return player2;
        }
        return null;
    }

    // position of the card on the player's field, or -1 if it is not there
    private int findSlot(Player player, Card card) {
        Card[] field = player.getField();
        for (int i = 0; i < field.length; i++) {
            if (field[i] == card) {
                return i;
            }
        }
        return -1;
    }

    private Player getOpponent(Player player) {
        if (player == player1) {
            return player2;
        }
        return player1;
    }

    private boolean isPlayerOfMatch(Player player) {
        return player == player1 || player == player2;
    }

    // life never goes below 0
    private void loseLife(Player player, int amount) {
        player.setLife(Math.max(0, player.getLife() - amount));
    }

    // adds the final scores of the game to the history
    private void saveScores() {
        // TODO: implement
        // option 1: save the score of both players (calculateFinalScore)
        // option 2: save only the score of the winner
    }

    private void resetPlayer(Player player) {
        player.setLife(Player.STARTING_LIFE);
        player.setPoints(0);
        player.setHand(new ArrayList<>());
        player.setField(new Card[Player.FIELD_SLOTS]);
        player.setTurnsPlayed(0);
        player.setBoughtThisTurn(false);
        if (player.getDeckTheme() == Theme.HEROES) {
            player.setDeck(Deck.createHeroDeck());
        } else {
            player.setDeck(Deck.createMonsterDeck());
        }
    }

    /**
     * @return first player
     */
    public Player getPlayer1() {
        return player1;
    }

    /**
     * @return second player
     */
    public Player getPlayer2() {
        return player2;
    }

    /**
     * @return dice used in the combats
     */
    public Dice getDice() {
        return dice;
    }

    /**
     * @return difficulty of the match
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * @return final scores of the games that already ended
     */
    public List<Integer> getScoreHistory() {
        return scoreHistory;
    }
}
