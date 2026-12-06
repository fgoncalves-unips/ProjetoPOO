package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Card;
import model.HeroCard;
import model.MonsterCard;

/**
 * Main menu of the game, with the buttons to start, see the difficulties or exit.
 */
public class MainMenuView extends BorderPane {

    private static final double CARD_WIDTH = 130;
    private static final double CARD_HEIGHT = 182;

    /**
     * Creates the main menu.
     *
     * @param navigator navigator used to change screens
     */
    public MainMenuView(Navigator navigator) {
        setPadding(new Insets(30, 48, 30, 48));
        getStyleClass().add("menu-background");

        Label title = new Label("Final Roll: Battle");
        title.getStyleClass().add("main-title");
        title.setStyle("-fx-font-size: 54px;");
        HBox header = new HBox(18, UIComponents.createDice(5, 46), title, UIComponents.createDice(3, 46));
        header.setAlignment(Pos.CENTER);

        Label subtitle = new Label("DUELO DE CARTAS E DADOS - 1 CONTRA 1");
        subtitle.getStyleClass().add("caps-subtitle");
        subtitle.setStyle("-fx-font-size: 12px;");

        VBox top = new VBox(8, header, subtitle);
        top.setAlignment(Pos.CENTER);

        // heroes on the left and monsters on the right, like a hand of cards
        Pane fan = createFan();

        Button btnStart = new Button("INICIAR");
        btnStart.getStyleClass().add("btn-primary");
        btnStart.setMinWidth(280);
        btnStart.setOnAction(e -> navigator.goToDuelSetup());

        Button btnDifficulties = new Button("DIFICULDADES");
        btnDifficulties.getStyleClass().add("btn-secondary");
        btnDifficulties.setMinWidth(280);
        btnDifficulties.setOnAction(e -> navigator.goToDifficulties());

        Button btnRules = new Button("REGRAS");
        btnRules.getStyleClass().add("btn-secondary");
        btnRules.setMinWidth(280);
        btnRules.setOnAction(e -> navigator.goToHowToPlay(true));

        Button btnExit = new Button("SAIR");
        btnExit.getStyleClass().add("btn-secondary");
        btnExit.setMinWidth(280);
        btnExit.setOnAction(e -> navigator.exit());

        VBox buttons = new VBox(12, btnStart, btnRules, btnDifficulties, btnExit);
        buttons.setAlignment(Pos.CENTER);

        VBox center = new VBox(22, top, fan, buttons);
        center.setAlignment(Pos.CENTER);
        setCenter(center);

        // maximum score of the session
        int maxScore = navigator.getController().getMaxScore();
        String recordText;
        if (maxScore == 0) {
            recordText = "PONTUAÇÃO MÁXIMA - AINDA SEM PARTIDAS";
        } else {
            recordText = "PONTUAÇÃO MÁXIMA - " + maxScore + " ("
                    + navigator.getController().getMaxScorePlayerName().toUpperCase() + ")";
        }
        Label lblRecord = new Label(recordText);
        lblRecord.getStyleClass().add("menu-record");
        BorderPane.setAlignment(lblRecord, Pos.CENTER);
        setBottom(lblRecord);
    }

    // six cards opened like a fan, three heroes and three monsters
    private Pane createFan() {
        Card[] cards = {
                new HeroCard("Fernarwen", 7, 2, ""),
                new HeroCard("Abdelram", 5, 5, ""),
                new HeroCard("Sir Daniel", 6, 4, ""),
                new MonsterCard("Benji The Third", 7, 3, ""),
                new MonsterCard("Demon Lord Mint", 3, 8, ""),
                new MonsterCard("Herrawton", 6, 4, "")
        };
        double[] angles = {-25, -15, -5, 5, 15, 25};
        double[] offsetsX = {-250, -150, -50, 50, 150, 250};
        double[] offsetsY = {38, 14, 2, 2, 14, 38};

        StackPane fan = new StackPane();
        fan.setMinHeight(CARD_HEIGHT + 50);
        fan.setMaxHeight(CARD_HEIGHT + 50);
        for (int i = 0; i < cards.length; i++) {
            StackPane cardView = UIComponents.createArtCard(cards[i], CARD_WIDTH, CARD_HEIGHT);
            cardView.setRotate(angles[i]);
            cardView.setTranslateX(offsetsX[i]);
            cardView.setTranslateY(offsetsY[i]);
            fan.getChildren().add(cardView);
        }
        return fan;
    }
}
