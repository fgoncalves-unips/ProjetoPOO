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
import model.Difficulty;
import model.Player;
import model.Theme;

/**
 * Second step of a new duel: after the names and the decks, the players choose the difficulty.
 * Each difficulty is shown in a card that lists what changes (cost of buying a card,
 * when a card can change mode and when the player can attack).
 */
public class DifficultiesView extends BorderPane {

    private Difficulty selected;
    private HBox cardsRow;

    /**
     * Creates the screen to choose the difficulty, with the last difficulty used already selected.
     *
     * @param navigator navigator used to change screens
     */
    public DifficultiesView(Navigator navigator) {
        GameController controller = navigator.getController();
        this.selected = controller.getDifficulty();
        setPadding(new Insets(28, 48, 28, 48));

        Label lblStep = new Label("NOVO DUELO - PASSO 2 DE 2");
        lblStep.getStyleClass().add("caps-subtitle");
        Label title = new Label("Escolher dificuldade");
        title.getStyleClass().add("section-title");
        Label lblHint = new Label("Clica num cartão para escolher. A dificuldade é igual para os dois jogadores.");
        lblHint.getStyleClass().add("secondary-text");
        Label lblPlayers = new Label(describePlayer(controller.getPlayer1()) + "   VS   "
                + describePlayer(controller.getPlayer2()));
        lblPlayers.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #e3f0ea;");

        VBox top = new VBox(6, lblStep, title, lblHint, lblPlayers);
        top.setAlignment(Pos.CENTER);
        top.setPadding(new Insets(0, 0, 18, 0));
        setTop(top);

        cardsRow = new HBox(22);
        cardsRow.setAlignment(Pos.CENTER);
        showCards();
        setCenter(cardsRow);

        Button btnBack = new Button("VOLTAR");
        btnBack.getStyleClass().add("btn-secondary");
        btnBack.setMinWidth(200);
        btnBack.setOnAction(e -> navigator.goToDuelSetup());

        Button btnStart = new Button("COMEÇAR DUELO");
        btnStart.getStyleClass().add("btn-primary");
        btnStart.setMinWidth(260);
        btnStart.setOnAction(e -> navigator.startMatch(selected));

        HBox bottom = new HBox(18, btnBack, btnStart);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(18, 0, 0, 0));
        setBottom(bottom);
    }

    // name and deck of a player, for example "Fernando (Heróis)"
    private String describePlayer(Player player) {
        String deck;
        if (player.getDeckTheme() == Theme.HEROES) {
            deck = "Heróis";
        } else {
            deck = "Monstros";
        }
        return player.getName() + " (" + deck + ")";
    }

    // draws the three cards again, to show which one is selected
    private void showCards() {
        cardsRow.getChildren().setAll(
                createDifficultyCard(Difficulty.EASY, "Fácil", "Para aprender o jogo",
                        "Sempre que quiseres, no teu turno",
                        "Em todos os teus turnos, a partir do 2.º"),
                createDifficultyCard(Difficulty.NORMAL, "Normal", "O jogo equilibrado",
                        "A carta espera 2 turnos teus depois de entrar em campo ou de mudar de modo",
                        "Em todos os teus turnos, a partir do 2.º"),
                createDifficultyCard(Difficulty.HARD, "Difícil", "Cada decisão conta",
                        "Nunca: a carta fica no modo em que foi invocada",
                        "Só nos teus turnos pares (2.º, 4.º, 6.º...)"));
    }

    private StackPane createDifficultyCard(Difficulty difficulty, String name, String tagline,
                                           String modeRule, String attackRule) {
        boolean active = selected == difficulty;

        Label lblName = new Label(name);
        lblName.getStyleClass().add("card-title");
        lblName.setStyle("-fx-font-size: 24px;");
        Label lblTagline = new Label(tagline);
        lblTagline.getStyleClass().add("secondary-text");

        VBox header = new VBox(2, lblName, lblTagline);

        VBox card = new VBox(14,
                header,
                createDivider(),
                createRule("COMPRAR UMA CARTA", difficulty.getBuyCost() + " pontos"),
                createDivider(),
                createRule("MUDAR DE MODO (ATQ / DEF)", modeRule),
                createDivider(),
                createRule("ATACAR", attackRule));
        card.setPrefWidth(290);
        card.setMinHeight(360);
        card.setMaxWidth(290);
        card.getStyleClass().add(active ? "panel-card-selected" : "panel-card");
        card.setStyle("-fx-cursor: hand;");

        StackPane wrapper = new StackPane(card);
        wrapper.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        if (active) {
            // the badge stays on the top border of the selected card
            Label badge = new Label("SELECIONADA");
            badge.getStyleClass().add("selected-badge");
            StackPane.setAlignment(badge, Pos.TOP_CENTER);
            badge.setTranslateY(-12);
            wrapper.getChildren().add(badge);
        }

        wrapper.setOnMouseClicked(e -> {
            selected = difficulty;
            showCards();
        });
        return wrapper;
    }

    // one line of the card: what the rule is about and what it says in this difficulty
    private VBox createRule(String label, String value) {
        Label lblLabel = new Label(label);
        lblLabel.getStyleClass().add("caps-subtitle");
        lblLabel.setStyle("-fx-font-size: 10px;");
        Label lblValue = new Label(value);
        lblValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #e3f0ea;");
        lblValue.setWrapText(true);
        return new VBox(4, lblLabel, lblValue);
    }

    private Region createDivider() {
        Region divider = new Region();
        divider.getStyleClass().add("card-divider");
        return divider;
    }
}
