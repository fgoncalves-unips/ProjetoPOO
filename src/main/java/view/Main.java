package view;

/**
 * Starting point of the program. It only starts the JavaFX application ({@link FinalRollApp}),
 * so the program does not start directly in a class that extends Application.
 */
public class Main {

    /**
     * Creates the starting point of the program. It is not used, because main is static.
     */
    public Main() {
    }

    /**
     * Starts the game with the JavaFX interface.
     *
     * @param args arguments of the command line (not used)
     */
    public static void main(String[] args) {
        FinalRollApp.main(args);
    }
}
