package view;

import controller.GameController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import model.Difficulty;
import model.HeroCard;
import model.MonsterCard;
import model.Theme;

/**
 * Screen where the players write their names and choose the deck and the difficulty
 * before starting the duel. It also shows the maximum score.
 */
public class DuelSetupView extends BorderPane {

    private Theme theme1;
    private Theme theme2;
    private Difficulty selectedDifficulty;

    private HBox decksRow1;
    private HBox decksRow2;
    private HBox difficultyOptions;

    /**
     * Creates the setup screen, filled with the choices of the last match.
     *
     * @param navigator navigator used to change screens
     */
    public DuelSetupView(Navigator navigator) {
        GameController controller = navigator.getController();
        this.theme1 = controller.getPlayer1().getDeckTheme();
        this.theme2 = controller.getPlayer2().getDeckTheme();
        this.selectedDifficulty = controller.getDifficulty();

        setPadding(new Insets(24, 48, 28, 48));

        Label title = new Label("Final Roll: Battle");
        title.getStyleClass().add("main-title");
        title.setStyle("-fx-font-size: 40px;");
        HBox header = new HBox(16, UIComponents.createDice(5, 36), title, UIComponents.createDice(3, 36));
        header.setAlignment(Pos.CENTER);
        Label subtitle = new Label("DUELO DE CARTAS E DADOS - 1 CONTRA 1");
        subtitle.getStyleClass().add("caps-subtitle");

        Button btnHelp = new Button("COMO JOGAR");
        btnHelp.getStyleClass().add("btn-secondary");
        btnHelp.setStyle("-fx-padding: 8px 18px; -fx-font-size: 11px;");
        btnHelp.setOnAction(e -> navigator.goToHowToPlay(false));

        Button btnMenu = new Button("MENU");
        btnMenu.getStyleClass().add("btn-secondary");
        btnMenu.setStyle("-fx-padding: 8px 18px; -fx-font-size: 11px;");
        btnMenu.setOnAction(e -> navigator.goToMainMenu());

        VBox centerTitle = new VBox(5, header, subtitle);
        centerTitle.setAlignment(Pos.CENTER);
        BorderPane topBar = new BorderPane();
        topBar.setCenter(centerTitle);
        topBar.setRight(btnHelp);
        topBar.setLeft(btnMenu);
        setTop(topBar);

        TextField txtName1 = new TextField(controller.getPlayer1().getName());
        txtName1.getStyleClass().add("text-input");
        TextField txtName2 = new TextField(controller.getPlayer2().getName());
        txtName2.getStyleClass().add("text-input");

        decksRow1 = new HBox(12);
        decksRow2 = new HBox(12);
        showDecks();

        Label lblVs = new Label("VS");
        lblVs.setStyle("-fx-font-family: 'Georgia', serif; -fx-font-size: 16px; "
                + "-fx-font-weight: bold; -fx-text-fill: #647c90;");

        HBox playersRow = new HBox(26,
                createPlayerPanel("JOGADOR 1", txtName1, decksRow1),
                lblVs,
                createPlayerPanel("JOGADOR 2", txtName2, decksRow2));
        playersRow.setAlignment(Pos.CENTER);

        // difficulty
        Label lblDifficulty = new Label("DIFICULDADE");
        lblDifficulty.getStyleClass().add("caps-subtitle");
        difficultyOptions = new HBox(10);
        difficultyOptions.setAlignment(Pos.CENTER);
        showDifficulties();
        VBox difficultyPanel = new VBox(10, lblDifficulty, difficultyOptions);
        difficultyPanel.getStyleClass().add("panel-card");
        difficultyPanel.setMinWidth(350);

        // maximum score
        Label lblRecordTitle = new Label("PONTUAÇÃO MÁXIMA");
        lblRecordTitle.getStyleClass().add("caps-subtitle");
        Label lblRecordValue = new Label(String.valueOf(controller.getMaxScore()));
        lblRecordValue.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #e3f0ea;");

        String recordOwner;
        if (controller.getScoreHistory().isEmpty()) {
            recordOwner = "Ainda sem partidas";
        } else {
            recordOwner = controller.getMaxScorePlayerName();
        }
        Label lblOwner = new Label(recordOwner);
        lblOwner.getStyleClass().add("secondary-text");
        Label lblFormula = new Label("vida restante + pontos");
        lblFormula.getStyleClass().add("secondary-text");

        HBox recordBody = new HBox(24, lblRecordValue, new VBox(2, lblOwner, lblFormula));
        recordBody.setAlignment(Pos.CENTER_LEFT);
        VBox recordPanel = new VBox(10, lblRecordTitle, recordBody);
        recordPanel.getStyleClass().add("panel-card");
        recordPanel.setMinWidth(350);

        HBox infoRow = new HBox(24, difficultyPanel, recordPanel);
        infoRow.setAlignment(Pos.CENTER);

        VBox center = new VBox(18, playersRow, infoRow);
        center.setAlignment(Pos.CENTER);
        setCenter(center);

        // only shown when the names are not valid
        Label lblError = new Label();
        lblError.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #f08a8a;");
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnStart = new Button("INICIAR DUELO");
        btnStart.getStyleClass().add("btn-primary");
        btnStart.setMinWidth(260);
        btnStart.setOnAction(e -> {
            String name1 = txtName1.getText().trim();
            String name2 = txtName2.getText().trim();
            if (name1.isEmpty()) {
                name1 = "Jogador 1";
            }
            if (name2.isEmpty()) {
                name2 = "Jogador 2";
            }
            if (name1.equalsIgnoreCase(name2)) {
                lblError.setText("Os dois jogadores não podem ter o mesmo nome");
                lblError.setVisible(true);
                lblError.setManaged(true);
                return;
            }
            navigator.startMatch(name1, theme1, name2, theme2, selectedDifficulty);
        });

        VBox bottom = new VBox(8, lblError, btnStart);
        bottom.setAlignment(Pos.CENTER);
        setBottom(bottom);
    }

    private VBox createPlayerPanel(String title, TextField txtName, HBox decksRow) {
        Label lblPlayer = new Label(title);
        lblPlayer.getStyleClass().add("caps-subtitle");

        Label lblName = new Label("NOME");
        lblName.getStyleClass().add("caps-subtitle");
        lblName.setStyle("-fx-font-size: 9px;");

        Label lblDeck = new Label("BARALHO");
        lblDeck.getStyleClass().add("caps-subtitle");

        decksRow.setAlignment(Pos.CENTER);

        VBox panel = new VBox(12, lblPlayer, new VBox(4, lblName, txtName), lblDeck, decksRow);
        panel.getStyleClass().add("panel-card");
        panel.setMinWidth(320);
        return panel;
    }

    // draws the deck options of both players again, to show the selected ones
    private void showDecks() {
        decksRow1.getChildren().setAll(
                createDeckOption(Theme.HEROES, "HERÓIS", theme1 == Theme.HEROES, 1),
                createDeckOption(Theme.MONSTERS, "MONSTROS", theme1 == Theme.MONSTERS, 1));
        decksRow2.getChildren().setAll(
                createDeckOption(Theme.HEROES, "HERÓIS", theme2 == Theme.HEROES, 2),
                createDeckOption(Theme.MONSTERS, "MONSTROS", theme2 == Theme.MONSTERS, 2));
    }

    private StackPane createDeckOption(Theme theme, String label, boolean active, int player) {
        StackPane option = new StackPane();
        option.setMinSize(130, 145);
        option.setMaxSize(130, 145);
        option.getStyleClass().add(active ? "deck-selector-card-active" : "deck-selector-card");

        Pane art;
        if (theme == Theme.HEROES) {
            art = UIComponents.createCardArt(new HeroCard("Sir Daniel", 6, 4, ""), 126, 141);
        } else {
            art = UIComponents.createCardArt(new MonsterCard("Benji The Third", 7, 3, ""), 126, 141);
        }
        Rectangle clip = new Rectangle(126, 141);
        clip.setArcWidth(18);
        clip.setArcHeight(18);
        art.setClip(clip);

        Label lblTheme = new Label(label);
        lblTheme.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #e3f0ea; "
                + "-fx-background-color: rgba(19, 28, 41, 0.78); -fx-padding: 3 8; -fx-background-radius: 999;");
        StackPane.setAlignment(lblTheme, Pos.BOTTOM_CENTER);
        StackPane.setMargin(lblTheme, new Insets(0, 0, 8, 0));

        option.getChildren().addAll(art, lblTheme);
        option.setOnMouseClicked(e -> {
            if (player == 1) {
                theme1 = theme;
            } else {
                theme2 = theme;
            }
            showDecks();
        });
        return option;
    }

    // draws the difficulty options again, to show the selected one
    private void showDifficulties() {
        difficultyOptions.getChildren().setAll(
                createDifficultyOption(Difficulty.EASY, "Fácil"),
                createDifficultyOption(Difficulty.NORMAL, "Normal"),
                createDifficultyOption(Difficulty.HARD, "Difícil"));
    }

    private VBox createDifficultyOption(Difficulty difficulty, String name) {
        boolean active = selectedDifficulty == difficulty;

        Label lblName = new Label(name);
        lblName.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: "
                + (active ? "#131c29" : "#e3f0ea") + ";");
        Label lblCost = new Label("compra " + difficulty.getBuyCost() + " pts");
        lblCost.setStyle("-fx-font-size: 9px; -fx-text-fill: " + (active ? "#334155" : "#8da1b2") + ";");

        VBox option = new VBox(2, lblName, lblCost);
        option.setAlignment(Pos.CENTER);
        option.setMinWidth(98);
        option.getStyleClass().add(active ? "difficulty-option-active" : "difficulty-option");
        option.setOnMouseClicked(e -> {
            selectedDifficulty = difficulty;
            showDifficulties();
        });
        return option;
    }
}
