package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Main menu of the game, with the buttons to start a duel, see the rules or exit.
 * The background is an illustration of the heroes and the monsters (see the CSS).
 */
public class MainMenuView extends BorderPane {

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

        Button btnStart = new Button("INICIAR");
        btnStart.getStyleClass().add("btn-primary");
        btnStart.setMinWidth(280);
        btnStart.setOnAction(e -> navigator.goToDuelSetup());

        Button btnRules = new Button("REGRAS");
        btnRules.getStyleClass().add("btn-secondary");
        btnRules.setMinWidth(280);
        btnRules.setOnAction(e -> navigator.goToHowToPlay(true));

        Button btnExit = new Button("SAIR");
        btnExit.getStyleClass().add("btn-secondary");
        btnExit.setMinWidth(280);
        btnExit.setOnAction(e -> navigator.exit());

        // the buttons are inside a stone panel, in the middle of the screen
        VBox buttons = new VBox(14, btnStart, btnRules, btnExit);
        buttons.setAlignment(Pos.CENTER);
        buttons.getStyleClass().addAll("panel-card", "menu-panel");
        buttons.setMaxWidth(Region.USE_PREF_SIZE);

        VBox center = new VBox(34, top, buttons);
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
}
