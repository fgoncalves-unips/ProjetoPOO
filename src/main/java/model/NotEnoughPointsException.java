package model;

/**
 * Thrown when a player does not have enough points for an action,
 * for example buying a card or using a reroll.
 */
public class NotEnoughPointsException extends Exception {

    /**
     * Creates the exception with a message that explains the problem.
     *
     * @param message description of the problem
     */
    public NotEnoughPointsException(String message) {
        super(message);
    }
}
