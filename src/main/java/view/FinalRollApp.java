package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * JavaFX application of the game. Creates the window and shows the main menu.
 */
public class FinalRollApp extends Application {

    /**
     * Creates the window with the style sheet and shows the main menu.
     *
     * @param primaryStage main window
     */
    @Override
    public void start(Stage primaryStage) {
        Navigator navigator = new Navigator(primaryStage);
        Scene scene = new Scene(navigator.getRoot(), 1024, 720);

        URL css = getClass().getResource("final-roll-battle.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        primaryStage.setTitle("Final Roll: Battle");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.setScene(scene);
        navigator.goToMainMenu();
        primaryStage.show();
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        launch(args);
    }
}
