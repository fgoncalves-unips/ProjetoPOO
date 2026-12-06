package view;

import controller.GameController;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Deck;
import model.Difficulty;
import model.Player;
import model.Theme;

/**
 * Changes between the screens of the application.
 * It keeps the GameController of the session, so the history of scores
 * (and the maximum score) stays between matches.
 */
public class Navigator {

    private Stage stage;
    private StackPane root;
    private GameController controller;

    /**
     * Creates the navigator and the controller of the session, with default players.
     *
     * @param stage main window of the application
     */
    public Navigator(Stage stage) {
        this.stage = stage;
        this.root = new StackPane();
        Player player1 = new Player("Jogador 1", Theme.HEROES, Deck.createHeroDeck());
        Player player2 = new Player("Jogador 2", Theme.MONSTERS, Deck.createMonsterDeck());
        this.controller = new GameController(player1, player2, Difficulty.NORMAL);
    }

    /**
     * Returns the root node where the screens are shown.
     *
     * @return root node where the screens are shown
     */
    public StackPane getRoot() {
        return root;
    }

    /**
     * Returns the controller of the game.
     *
     * @return controller of the game
     */
    public GameController getController() {
        return controller;
    }

    private void show(Node screen) {
        root.getChildren().setAll(screen);
    }

    /**
     * Shows the main menu.
     */
    public void goToMainMenu() {
        show(new MainMenuView(this));
    }

    /**
     * Shows the screen to choose the difficulty. It is the second step of a new duel,
     * after the names and the decks were saved with {@link #saveDuelSetup}.
     */
    public void goToDifficulties() {
        show(new DifficultiesView(this));
    }

    /**
     * Shows the screen to set up the duel (names and decks).
     */
    public void goToDuelSetup() {
        show(new DuelSetupView(this));
    }

    /**
     * Shows the screen with the rules of the game.
     *
     * @param fromMenu true if the screen was opened from the main menu
     */
    public void goToHowToPlay(boolean fromMenu) {
        show(new HowToPlayView(this, fromMenu));
    }

    /**
     * Saves the names and the decks chosen in the setup of the duel.
     * An empty name is replaced by "Jogador 1" or "Jogador 2".
     *
     * @param name1  name of player 1
     * @param theme1 deck of player 1
     * @param name2  name of player 2
     * @param theme2 deck of player 2
     */
    public void saveDuelSetup(String name1, Theme theme1, String name2, Theme theme2) {
        Player player1 = controller.getPlayer1();
        Player player2 = controller.getPlayer2();

        if (name1.isBlank()) {
            player1.setName("Jogador 1");
        } else {
            player1.setName(name1.trim());
        }
        if (name2.isBlank()) {
            player2.setName("Jogador 2");
        } else {
            player2.setName(name2.trim());
        }
        player1.setDeckTheme(theme1);
        player2.setDeckTheme(theme2);
    }

    /**
     * Starts a new match with the saved names and decks and the chosen difficulty,
     * and shows the board.
     *
     * @param difficulty difficulty of the match
     */
    public void startMatch(Difficulty difficulty) {
        controller.setDifficulty(difficulty);
        controller.startGame();
        show(new BoardView(this));
    }

    /**
     * Shows the end of the match, with the winner and the scores.
     *
     * @param reason text that explains why the match ended
     * @param oldMaxScore maximum score before this match
     */
    public void goToGameOver(String reason, int oldMaxScore) {
        show(new GameOverView(this, reason, oldMaxScore));
    }

    /**
     * Closes the application.
     */
    public void exit() {
        stage.close();
    }
}
