package model;

/**
 * Thrown when a player tries to do something that the rules of the game do not allow,
 * for example buying two cards in the same turn or playing a card in an occupied slot.
 */
public class InvalidActionException extends Exception {

    /**
     * Creates the exception with a message that explains the problem.
     *
     * @param message description of the problem
     */
    public InvalidActionException(String message) {
        super(message);
    }
}
