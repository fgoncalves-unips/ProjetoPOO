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

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controls a match between two players.
 * Keeps the state of the turn (who is playing, what was already done in the turn),
 * resolves the combats with the dice, applies rerolls and keeps the history of
 * scores to know the maximum score.
 * The view (JavaFX or console) only calls the methods of this class to change the game.
 */
public class GameController {

    /** Points the attacker gets when it destroys the defending card. */
    public static final int POINTS_PER_VICTORY = 20;

    /** Points needed to roll the dice again. */
    public static final int REROLL_COST = 30;

    /** Cards each player gets for free in the hand when the game starts. */
    public static final int STARTING_HAND = 2;

    /** File where the scores of the games are saved. */
    public static final String SCORES_FILE = "scores.csv";

    private Player player1;
    private Player player2;
    private Dice dice;
    private Difficulty difficulty;
    private List<Integer> scoreHistory;
    private ScoreFileHandler scoreFile;

    // name of the player that has the maximum score
    private String maxScorePlayerName;

    // state of the current turn
    private Player currentPlayer;
    private Player opponent;
    private boolean summonedThisTurn;
    private List<Card> attackedThisTurn;

    // state of the combat that is waiting to be resolved
    private Card combatAttacker;
    private Card combatDefender;
    private int attackerRoll;
    private int defenderRoll;

    // set when the game ends (also when a player gives up)
    private Player winner;

    /**
     * Creates the controller of a match.
     * If no difficulty is given, the easy difficulty is used.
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
        }
        this.player1 = player1;
        this.player2 = player2;
        this.difficulty = difficulty;
        this.dice = new Dice();
        this.scoreHistory = new ArrayList<>();
        this.maxScorePlayerName = "";
        this.attackedThisTurn = new ArrayList<>();
        this.currentPlayer = player1;
        this.opponent = player2;

        // scores of the previous games, saved in the file
        this.scoreFile = new ScoreFileHandler(SCORES_FILE);
        try {
            scoreFile.loadScores(this);
        } catch (FileNotFoundException e) {
            // first time the game runs, there are no scores yet
        } catch (IOException e) {
            System.out.println("Could not read the scores: " + e.getMessage());
        }
    }

    /**
     * Starts a new game.
     * Both players go back to 100 life and 0 points, get a new shuffled deck
     * and 2 free cards in the hand. Then the first turn of player 1 starts.
     * The score history is kept, so the maximum score stays between games.
     *
     * @throws IllegalArgumentException if both players have the same name
     */
    public void startGame() {
        if (player1.getName().trim().equalsIgnoreCase(player2.getName().trim())) {
            throw new IllegalArgumentException("The two players cannot have the same name.");
        }
        resetPlayer(player1);
        resetPlayer(player2);
        currentPlayer = player1;
        opponent = player2;
        winner = null;
        clearTurnState();
        currentPlayer.startNewTurn();
    }

    /**
     * Buys one card from the deck of the current player.
     *
     * @throws InvalidActionException   if the player already bought a card this turn or the deck is empty
     * @throws NotEnoughPointsException if the player does not have enough points
     */
    public void buyCard() throws InvalidActionException, NotEnoughPointsException {
        checkGameNotOver();
        checkNoCombatPending();
        currentPlayer.draw(currentPlayer.getDeck(), difficulty);
    }

    /**
     * Puts a card of the hand of the current player on the field.
     * Only one card can be summoned per turn.
     *
     * @param handIndex position of the card in the hand
     * @param slot      slot of the field (0 to 2)
     * @param mode      mode of the card (attack or defense)
     * @throws InvalidActionException if a card was already summoned this turn or the move is not valid
     */
    public void summonCard(int handIndex, int slot, Mode mode) throws InvalidActionException {
        checkGameNotOver();
        checkNoCombatPending();
        if (summonedThisTurn) {
            throw new InvalidActionException("You can only summon one card per turn.");
        }
        currentPlayer.playCardOnField(handIndex, slot, mode);
        summonedThisTurn = true;
    }

    /**
     * Changes the mode (attack/defense) of a card on the field of the current player,
     * if the difficulty allows it.
     *
     * @param slot slot of the field (0 to 2)
     * @throws InvalidActionException if there is no card in the slot or the mode cannot be changed
     */
    public void changeMode(int slot) throws InvalidActionException {
        checkGameNotOver();
        checkNoCombatPending();
        if (slot < 0 || slot >= Player.FIELD_SLOTS || currentPlayer.getField()[slot] == null) {
            throw new InvalidActionException("There is no card in that slot.");
        }
        Card card = currentPlayer.getField()[slot];
        if (!card.canChangeMode(difficulty)) {
            throw new InvalidActionException(card.getName() + " cannot change mode now.");
        }
        if (card.getMode() == Mode.ATTACK) {
            card.setMode(Mode.DEFENSE);
        } else {
            card.setMode(Mode.ATTACK);
        }
        card.setTurnsSinceModeChange(0);
    }

    /**
     * Checks if the current player can attack in this turn.
     * Nobody attacks in their first turn and, in hard mode, only in even turns.
     *
     * @return true if attacks are allowed in this turn
     */
    public boolean canAttack() {
        if (isGameOver()) {
            return false;
        }
        int turn = currentPlayer.getTurnsPlayed();
        if (turn <= 1) {
            return false;
        }
        if (difficulty == Difficulty.HARD) {
            return turn % 2 == 0;
        }
        return true;
    }

    /**
     * Checks if a card of the current player can still attack in this turn:
     * it has to be in attack mode and not have attacked yet.
     *
     * @param card card on the field of the current player
     * @return true if the card can attack
     */
    public boolean canCardAttack(Card card) {
        return card != null
                && card.getMode() == Mode.ATTACK
                && findSlot(currentPlayer, card) != -1
                && !attackedThisTurn.contains(card);
    }

    /**
     * Checks if the current player has at least one card that can attack now.
     *
     * @return true if an attack can be started
     */
    public boolean hasCardToAttack() {
        if (!canAttack()) {
            return false;
        }
        for (Card card : currentPlayer.getField()) {
            if (canCardAttack(card)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Starts a combat: checks if the attack is valid and rolls the dice of both cards.
     * After this, the player can use a reroll and then the combat is resolved with resolveCombat.
     *
     * @param attacker card of the current player that attacks
     * @param defender card of the opponent that is attacked, or null if the opponent has no cards on the field
     * @throws InvalidActionException if the attack is not allowed
     */
    public void startCombat(Card attacker, Card defender) throws InvalidActionException {
        checkGameNotOver();
        checkNoCombatPending();
        if (!canAttack()) {
            throw new InvalidActionException("You cannot attack in this turn.");
        }
        if (!canCardAttack(attacker)) {
            throw new InvalidActionException("This card cannot attack now.");
        }
        if (defender == null) {
            if (hasCardsOnField(opponent)) {
                throw new InvalidActionException("You have to choose a card of the opponent to attack.");
            }
        } else if (findSlot(opponent, defender) == -1) {
            throw new InvalidActionException("The defending card is not on the opponent's field.");
        }

        combatAttacker = attacker;
        combatDefender = defender;
        attackerRoll = dice.roll();
        if (defender != null) {
            defenderRoll = dice.roll();
        } else {
            defenderRoll = 0;
        }
    }

    /**
     * Resolves a combat between two cards, using the dice already rolled in startCombat
     * (if the combat was not started yet, it is started here).
     * Attacker wins: the defender is destroyed and, if it was in attack mode, its owner loses life
     * equal to the difference between the two powers. The attacker's owner gets 20 points.
     * Defender wins: the attacker's owner loses life equal to the difference between the two powers.
     * The attacker is destroyed only if the defender was in attack mode; a card in defense mode
     * blocks the attack without destroying the attacker.
     * Tie: both cards are destroyed.
     * If there is no defender, the opponent loses life equal to the attacker's power.
     *
     * @param attacker card that attacks
     * @param defender card that defends, or null if the opponent has no cards on the field
     * @throws InvalidActionException if the attack is not allowed
     */
    public void resolveCombat(Card attacker, Card defender) throws InvalidActionException {
        if (!isCombatPending() || combatAttacker != attacker || combatDefender != defender) {
            startCombat(attacker, defender);
        }

        int attackPower = getAttackerPower();

        if (defender == null) {
            loseLife(opponent, attackPower);
        } else {
            int defensePower = getDefenderPower();
            if (attackPower > defensePower) {
                opponent.destroyCardOnField(findSlot(opponent, defender));
                if (defender.getMode() == Mode.ATTACK) {
                    loseLife(opponent, attackPower - defensePower);
                }
                currentPlayer.earnPoints(POINTS_PER_VICTORY);
            } else if (defensePower > attackPower) {
                if (defender.getMode() == Mode.ATTACK) {
                    currentPlayer.destroyCardOnField(findSlot(currentPlayer, attacker));
                }
                loseLife(currentPlayer, defensePower - attackPower);
            } else {
                opponent.destroyCardOnField(findSlot(opponent, defender));
                currentPlayer.destroyCardOnField(findSlot(currentPlayer, attacker));
            }
        }

        attackedThisTurn.add(attacker);
        combatAttacker = null;
        combatDefender = null;

        if (opponent.getLife() <= 0) {
            endGame(currentPlayer);
        } else if (currentPlayer.getLife() <= 0) {
            endGame(opponent);
        }
    }

    /**
     * Lets the attacking player roll the dice again, paying 30 points.
     * It can only be used after the dice of a combat were rolled and before it is resolved.
     *
     * @param player player that wants the reroll (must be the attacking player)
     * @return new result of the dice (1 to 6)
     * @throws NotEnoughPointsException if the player has less than 30 points
     * @throws InvalidActionException   if there is no combat waiting or it is not the player's turn
     */
    public int applyReroll(Player player) throws NotEnoughPointsException, InvalidActionException {
        if (!isCombatPending()) {
            throw new InvalidActionException("You can only reroll after the dice are rolled.");
        }
        if (player != currentPlayer) {
            throw new InvalidActionException("Only the attacking player can reroll.");
        }
        player.spendPoints(REROLL_COST);
        attackerRoll = dice.roll();
        return attackerRoll;
    }

    /**
     * Ends the turn of the current player and starts the turn of the opponent.
     * If no player can attack again (no cards left to play and no card that is or can be
     * in attack mode), the game ends and the player with the highest final score wins.
     *
     * @param current  player whose turn is ending
     * @param opponent the other player
     * @throws InvalidActionException if it is not the turn of that player, a combat is waiting
     *                                or the game is already over
     */
    public void executeTurn(Player current, Player opponent) throws InvalidActionException {
        checkGameNotOver();
        checkNoCombatPending();
        if (current != this.currentPlayer || opponent != this.opponent) {
            throw new InvalidActionException("It is not the turn of " + current.getName() + ".");
        }
        if (!canStillAttack(player1) && !canStillAttack(player2)) {
            endGame(getHighestScorePlayer());
            return;
        }
        this.currentPlayer = opponent;
        this.opponent = current;
        clearTurnState();
        this.currentPlayer.startNewTurn();
    }

    /**
     * The player gives up the game and the other player wins.
     *
     * @param player player that gives up
     */
    public void giveUp(Player player) {
        if (isGameOver()) {
            return;
        }
        combatAttacker = null;
        combatDefender = null;
        if (player == player1) {
            endGame(player2);
        } else {
            endGame(player1);
        }
    }

    /**
     * Returns the highest final score saved in the history of games.
     *
     * @return maximum score, or 0 if no game has ended yet
     */
    public int getMaxScore() {
        int max = 0;
        for (int score : scoreHistory) {
            if (score > max) {
                max = score;
            }
        }
        return max;
    }

    /**
     * Returns the name of the player that got the maximum score, or an empty text if there is none.
     *
     * @return name of the player that got the maximum score, or an empty text if there is none
     */
    public String getMaxScorePlayerName() {
        return maxScorePlayerName;
    }

    /**
     * Returns true if the game is over (a player has no life left or gave up).
     *
     * @return true if the game is over (a player has no life left or gave up)
     */
    public boolean isGameOver() {
        return winner != null;
    }

    /**
     * Returns the player that won the game, or null if the game is not over.
     *
     * @return the player that won the game, or null if the game is not over
     */
    public Player getWinner() {
        return winner;
    }

    /**
     * Returns true if the dice of a combat were rolled and the combat was not resolved yet.
     *
     * @return true if the dice of a combat were rolled and the combat was not resolved yet
     */
    public boolean isCombatPending() {
        return combatAttacker != null;
    }

    /**
     * Returns the power of the attacker in the current combat (value times dice).
     *
     * @return power of the attacker in the current combat (value times dice)
     */
    public int getAttackerPower() {
        if (combatAttacker == null) {
            return 0;
        }
        return combatAttacker.calculatePower(attackerRoll);
    }

    /**
     * Returns the power of the defender in the current combat, or 0 if it is a direct attack.
     *
     * @return power of the defender in the current combat, or 0 if it is a direct attack
     */
    public int getDefenderPower() {
        if (combatDefender == null) {
            return 0;
        }
        return combatDefender.calculatePower(defenderRoll);
    }

    /**
     * Adds a score to the history of games and updates the name of the
     * player with the maximum score. Used when a game ends and when the
     * scores are read from the file.
     *
     * @param name  name of the winner
     * @param score final score of the winner
     */
    public void addScore(String name, int score) {
        if (scoreHistory.isEmpty() || score > getMaxScore()) {
            maxScorePlayerName = name;
        }
        scoreHistory.add(score);
    }

    // the winner's final score goes to the history and to the file
    private void endGame(Player winner) {
        this.winner = winner;
        int score = winner.calculateFinalScore();
        addScore(winner.getName(), score);
        try {
            scoreFile.saveScore(winner.getName(), score);
        } catch (IOException e) {
            System.out.println("Could not save the score: " + e.getMessage());
        }
    }

    private void checkGameNotOver() throws InvalidActionException {
        if (isGameOver()) {
            throw new InvalidActionException("The game is already over.");
        }
    }

    private void checkNoCombatPending() throws InvalidActionException {
        if (isCombatPending()) {
            throw new InvalidActionException("Finish the combat first.");
        }
    }

    private void clearTurnState() {
        summonedThisTurn = false;
        attackedThisTurn.clear();
        combatAttacker = null;
        combatDefender = null;
        attackerRoll = 0;
        defenderRoll = 0;
    }

    // true if the player can still attack in a future turn: has a card in attack mode,
    // a card in defense that can change mode (not in hard mode), or cards to buy or
    // summon and a free slot to put them
    private boolean canStillAttack(Player player) {
        boolean freeSlot = false;
        for (Card card : player.getField()) {
            if (card == null) {
                freeSlot = true;
            } else if (card.getMode() == Mode.ATTACK || difficulty != Difficulty.HARD) {
                return true;
            }
        }
        return freeSlot && (player.getDeck().size() > 0 || !player.getHand().isEmpty());
    }

    // player with the highest final score; if it is a tie, the one with more life,
    // and if it is still a tie, player 2 (because player 1 started the game)
    private Player getHighestScorePlayer() {
        int score1 = player1.calculateFinalScore();
        int score2 = player2.calculateFinalScore();
        if (score1 != score2) {
            return score1 > score2 ? player1 : player2;
        }
        if (player1.getLife() > player2.getLife()) {
            return player1;
        }
        return player2;
    }

    private boolean hasCardsOnField(Player player) {
        for (Card card : player.getField()) {
            if (card != null) {
                return true;
            }
        }
        return false;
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

    // life never goes below 0
    private void loseLife(Player player, int amount) {
        player.setLife(Math.max(0, player.getLife() - amount));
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
        for (int i = 0; i < STARTING_HAND; i++) {
            Card card = player.getDeck().draw();
            if (card != null) {
                player.getHand().add(card);
            }
        }
    }

    /**
     * Returns the player whose turn it is.
     *
     * @return player whose turn it is
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns the player that is waiting for the next turn.
     *
     * @return player that is waiting for the next turn
     */
    public Player getOpponent() {
        return opponent;
    }

    /**
     * Returns true if the current player already summoned a card this turn.
     *
     * @return true if the current player already summoned a card this turn
     */
    public boolean isSummonedThisTurn() {
        return summonedThisTurn;
    }

    /**
     * Returns the card that attacks in the current combat, or null if there is no combat.
     *
     * @return card that attacks in the current combat, or null if there is no combat
     */
    public Card getCombatAttacker() {
        return combatAttacker;
    }

    /**
     * Returns the card that defends in the current combat, or null (no combat or direct attack).
     *
     * @return card that defends in the current combat, or null (no combat or direct attack)
     */
    public Card getCombatDefender() {
        return combatDefender;
    }

    /**
     * Returns the dice result of the attacker in the current combat.
     *
     * @return dice result of the attacker in the current combat
     */
    public int getAttackerRoll() {
        return attackerRoll;
    }

    /**
     * Returns the dice result of the defender in the current combat.
     *
     * @return dice result of the defender in the current combat
     */
    public int getDefenderRoll() {
        return defenderRoll;
    }

    /**
     * Returns the first player.
     *
     * @return first player
     */
    public Player getPlayer1() {
        return player1;
    }

    /**
     * Returns the second player.
     *
     * @return second player
     */
    public Player getPlayer2() {
        return player2;
    }

    /**
     * Returns the dice used in the combats.
     *
     * @return dice used in the combats
     */
    public Dice getDice() {
        return dice;
    }

    /**
     * Returns the difficulty of the match.
     *
     * @return difficulty of the match
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Changes the difficulty. Used before starting a new game.
     *
     * @param difficulty new difficulty
     */
    public void setDifficulty(Difficulty difficulty) {
        if (difficulty != null) {
            this.difficulty = difficulty;
        }
    }

    /**
     * Returns the final scores of the games that already ended.
     *
     * @return final scores of the games that already ended
     */
    public List<Integer> getScoreHistory() {
        return scoreHistory;
    }
}
