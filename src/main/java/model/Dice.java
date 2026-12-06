package model;

import java.util.Random;

/**
 * Six-sided dice used in the battles.
 */
public class Dice {

    /** Number of faces of the dice. */
    public static final int FACES = 6;

    private Random random;

    // 0 means the dice was not rolled yet
    private int lastResult;

    /**
     * Creates a new dice that was not rolled yet.
     */
    public Dice() {
        this.random = new Random();
        this.lastResult = 0;
    }

    /**
     * Rolls the dice and keeps the result as the last result.
     * The result is a random number from 1 to 6, using java.util.Random.
     *
     * @return result of the roll (1 to 6)
     */
    public int roll() {
        this.lastResult = random.nextInt(FACES) + 1;
        return this.lastResult;
    }

    /**
     * Returns the result of the last roll, or 0 if the dice was not rolled yet.
     *
     * @return result of the last roll, or 0 if the dice was not rolled yet
     */
    public int getLastResult() {
        return lastResult;
    }

    /**
     * Sets the result of the last roll.
     *
     * @param lastResult result of the last roll
     */
    public void setLastResult(int lastResult) {
        this.lastResult = lastResult;
    }

    @Override
    public String toString() {
        if (lastResult == 0) {
            return "Dice (not rolled yet)";
        }
        return "Dice (last result: " + lastResult + ")";
    }
}