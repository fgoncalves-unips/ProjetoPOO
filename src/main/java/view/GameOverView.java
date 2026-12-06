package view;

import controller.GameController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Card;
import model.HeroCard;
import model.MonsterCard;
import model.Player;
import model.Theme;

/**
 * Screen shown at the end of a match, with the winner, the final score
 * and the maximum score.
 */
public class GameOverView extends StackPane {

    /**
     * Creates the end screen.
     *
     * @param navigator   navigator used to change screens
     * @param reason      text that explains why the match ended
     * @param oldMaxScore maximum score before this match
     */
    public GameOverView(Navigator navigator, String reason, int oldMaxScore) {
        GameController controller = navigator.getController();
        Player winner = controller.getWinner();
        setPadding(new Insets(40));

        Card leftCard;
        Card rightCard;
        if (winner.getDeckTheme() == Theme.HEROES) {
            leftCard = new HeroCard("Sir Daniel", 6, 4, "");
            rightCard = new HeroCard("Fernarwen", 7, 2, "");
        } else {
            leftCard = new MonsterCard("Benji The Third", 7, 3, "");
            rightCard = new MonsterCard("Herrawton", 6, 4, "");
        }
        StackPane leftView = UIComponents.createArtCard(leftCard, 150, 210);
        leftView.setRotate(-8);
        StackPane rightView = UIComponents.createArtCard(rightCard, 150, 210);
        rightView.setRotate(8);
        HBox backgroundCards = new HBox(520, leftView, rightView);
        backgroundCards.setAlignment(Pos.CENTER);

        Label lblSub = new Label("FIM DA PARTIDA");
        lblSub.getStyleClass().add("caps-subtitle");

        Label lblWinner = new Label(winner.getName() + " venceu!");
        lblWinner.getStyleClass().add("main-title");

        Label lblReason = new Label(reason);
        lblReason.getStyleClass().add("secondary-text");

        int finalScore = winner.calculateFinalScore();
        VBox scoreBox = new VBox(12,
                createScoreRow("Vida restante", String.valueOf(Math.max(0, winner.getLife())), false),
                createScoreRow("Pontos acumulados", "+ " + winner.getPoints(), false),
                createDivider(),
                createScoreRow("Pontuação final", String.valueOf(finalScore), true));
        scoreBox.getStyleClass().add("panel-card");
        scoreBox.setMaxWidth(360);

        String recordText;
        if (finalScore > oldMaxScore) {
            recordText = "NOVA PONTUAÇÃO MÁXIMA - ANTES " + oldMaxScore;
        } else {
            recordText = "PONTUAÇÃO MÁXIMA ATUAL - " + controller.getMaxScore()
                    + " (" + controller.getMaxScorePlayerName() + ")";
        }
        Label lblRecord = new Label(recordText);
        lblRecord.getStyleClass().add("selected-badge");
        lblRecord.setStyle("-fx-padding: 7px 20px; -fx-font-size: 11px;");

        Button btnPlayAgain = new Button("JOGAR DE NOVO");
        btnPlayAgain.getStyleClass().add("btn-primary");
        btnPlayAgain.setOnAction(e -> navigator.goToDuelSetup());

        Button btnMenu = new Button("MENU INICIAL");
        btnMenu.getStyleClass().add("btn-secondary");
        btnMenu.setOnAction(e -> navigator.goToMainMenu());

        HBox buttons = new HBox(14, btnPlayAgain, btnMenu);
        buttons.setAlignment(Pos.CENTER);

        VBox content = new VBox(16, lblSub, lblWinner, lblReason, scoreBox, lblRecord, buttons);
        content.setAlignment(Pos.CENTER);
        getChildren().addAll(backgroundCards, content);
    }

    private BorderPane createScoreRow(String label, String value, boolean highlight) {
        Label lblLabel = new Label(label);
        lblLabel.getStyleClass().add("secondary-text");
        Label lblValue = new Label(value);
        lblValue.setStyle("-fx-font-weight: bold; -fx-text-fill: #e3f0ea; -fx-font-size: "
                + (highlight ? "26px;" : "15px;"));
        BorderPane row = new BorderPane();
        row.setLeft(lblLabel);
        row.setRight(lblValue);
        return row;
    }

    private Region createDivider() {
        Region divider = new Region();
        divider.getStyleClass().add("card-divider");
        return divider;
    }
}
