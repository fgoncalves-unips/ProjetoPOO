package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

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

    /**
     * Loads the fonts that come with the game, in the folder fonts of the resources.
     */
    public static void loadFonts() {
        String[] files = {"Cinzel-Regular.ttf", "Cinzel-Bold.ttf"};
        for (String file : files) {
            InputStream in = FinalRollApp.class.getResourceAsStream("/fonts/" + file);
            if (in != null) {
                Font.loadFont(in, 12);
            }
        }
    }

    /**
     * Creates a small stylesheet with the fonts of the titles and the buttons.
     * JavaFX does not try a second font when the first one is missing, so the fonts are chosen here.
     * Cinzel is used everywhere if it is in the fonts folder. Without it, the big titles use
     * Felix Titling (if it is installed) and the rest uses Palatino Linotype.
     *
     * @return the stylesheet, as a data URL to add to the scene
     */
    public static String titleFontStylesheet() {
        String textFamily = "Palatino Linotype";
        String titleFamily = "Palatino Linotype";
        if (Font.getFamilies().contains("Cinzel")) {
            textFamily = "Cinzel";
            titleFamily = "Cinzel";
        } else if (Font.getFamilies().contains("Felix Titling")) {
            titleFamily = "Felix Titling";
        }
        String css = ".card-title, .caps-subtitle, .big-number, "
                + ".btn-primary, .btn-secondary, .btn-danger, .selected-badge, .rule-number-badge, "
                + ".deck-option-label, .menu-record, .hud-turn-badge, .hud-player-name, "
                + ".hud-life-value, .deck-count, .dice-power, .score-value-big { -fx-font-family: \""
                + textFamily + "\"; }\n"
                + ".main-title, .section-title, .vs-label, .turn-title { -fx-font-family: \""
                + titleFamily + "\"; }";
        return "data:text/css;base64," + Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public void start(Stage primaryStage) {
        loadFonts();
        Navigator navigator = new Navigator(primaryStage);
        Scene scene = new Scene(navigator.getRoot(), 1024, 720);

        String cssUrl = resolveCssUrl();
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl);
            scene.getStylesheets().add(titleFontStylesheet());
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