package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JavaFX application of the game. Creates the window and shows the main menu.
 */
public class FinalRollApp extends Application {

    /**
     * Creates the JavaFX application. JavaFX calls it when the application is launched.
     */
    public FinalRollApp() {
    }

    // looks for the CSS in the classpath and, if it is not there, in the project folders
    private String resolveCssUrl() {
        URL res = getClass().getResource("/final-roll-battle.css");
        if (res == null) {
            res = getClass().getResource("/view/final-roll-battle.css");
        }
        if (res != null) {
            return res.toExternalForm();
        }
        String[] candidates = {
                "src/main/resources/final-roll-battle.css",
                "src/main/resources/view/final-roll-battle.css",
                "src/view/final-roll-battle.css",
                "src/final-roll-battle.css",
                "final-roll-battle.css"
        };
        for (String c : candidates) {
            Path p = Path.of(c);
            if (Files.exists(p)) {
                return p.toUri().toString();
            }
        }
        return null;
    }

    @Override
    public void start(Stage primaryStage) {
        Navigator navigator = new Navigator(primaryStage);
        Scene scene = new Scene(navigator.getRoot(), 1024, 720);

        String cssUrl = resolveCssUrl();
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl);
        } else {
            System.out.println("CSS não encontrado: final-roll-battle.css");
        }

        primaryStage.setTitle("Final Roll: Battle");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.setScene(scene);
        navigator.goToMainMenu();
        primaryStage.show();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args arguments of the command line (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}