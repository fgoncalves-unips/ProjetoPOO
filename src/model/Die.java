package model;

import java.util.Random;

/**
 * Six-sided die used in the battles.
 */
public class Die {

    /** Number of faces of the die. */
    public static final int FACES = 6;

    private Random random;

    // 0 means the die was not rolled yet
    private int lastResult;

    /**
     * Creates a new die that was not rolled yet.
     */
    public Die() {
        this.random = new Random();
        this.lastResult = 0;
    }

    /**
     * Rolls the die and keeps the result as the last result.
     * The result is a random number from 1 to 6, using java.util.Random.
     *
     * @return result of the roll (1 to 6)
     */
    public int roll() {
        // TODO: implement
        return 0;
    }

    /**
     * @return result of the last roll, or 0 if the die was not rolled yet
     */
    public int getLastResult() {
        return lastResult;
    }

    /**
     * @param lastResult result of the last roll
     */
    public void setLastResult(int lastResult) {
        this.lastResult = lastResult;
    }

    @Override
    public String toString() {
        if (lastResult == 0) {
            return "Die (not rolled yet)";
        }
        return "Die (last result: " + lastResult + ")";
    }
}
