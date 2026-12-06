package view;

import controller.GameController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Card;
import model.InvalidActionException;
import model.Mode;
import model.NotEnoughPointsException;
import model.Player;
import model.Theme;
import view.UIComponents;

/**
 * Main screen of the match: the hand and field of each player, the dice of the combat
 * and the buttons of the turn.
 * The view only shows the game and sends the actions of the player to the GameController,
 * which checks the rules and changes the model.
 */
public class BoardView extends StackPane {

    private view.Navigator navigator;
    private GameController controller;

    // what the player selected on the screen
    private Integer selectedHandIndex;
    private boolean choosingAttacker;
    private Card selectedAttacker;

    private String message;

    private BorderPane mainLayout;
    private StackPane modalLayer;

    /**
     * Creates the board of a match that was already started in the controller.
     *
     * @param navigator navigator used to change screens
     */
    public BoardView(Navigator navigator) {
        this.navigator = navigator;
        this.controller = navigator.getController();
        this.message = "Início do turno - +5 pontos - 1 compra e 1 invocação por turno";

        getStyleClass().add("board-background");
        mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(12, 24, 14, 24));
        modalLayer = new StackPane();
        modalLayer.setVisible(false);
        modalLayer.setMinSize(0, 0);
        getChildren().addAll(mainLayout, modalLayer);

        render();
        showPassKeyboard();
    }

    // number of the turn in the match (counts the turns of both players)
    private int turnNumber() {
        return controller.getPlayer1().getTurnsPlayed() + controller.getPlayer2().getTurnsPlayed();
    }

    // draws the whole board again with the current state of the game
    private void render() {
        Player current = controller.getCurrentPlayer();
        Player opponent = controller.getOpponent();

        // hidden hand of the opponent
        HBox opponentHand = new HBox(8);
        opponentHand.setAlignment(Pos.CENTER);
        for (int i = 0; i < opponent.getHand().size(); i++) {
            opponentHand.getChildren().add(UIComponents.createCardBack(46, 36));
        }

        Label lblTurn = new Label("Turno " + turnNumber());
        lblTurn.getStyleClass().add("turn-title");
        Label lblTurnInfo = new Label(UIComponents.difficultyName(controller.getDifficulty()).toUpperCase()
                + " - " + current.getName().toUpperCase());
        lblTurnInfo.getStyleClass().add("caps-subtitle");
        VBox turnInfo = new VBox(2, lblTurn, lblTurnInfo);
        turnInfo.setAlignment(Pos.TOP_RIGHT);

        BorderPane topBar = new BorderPane();
        topBar.setCenter(opponentHand);
        topBar.setRight(turnInfo);
        mainLayout.setTop(topBar);

        HBox opponentRow = new HBox(20,
                createPlayerHud(opponent, false),
                createField(opponent, false),
                UIComponents.createDeckPile(opponent.getDeck().size()));
        opponentRow.setAlignment(Pos.CENTER);

        HBox currentRow = new HBox(20,
                createPlayerHud(current, true),
                createField(current, true),
                UIComponents.createDeckPile(current.getDeck().size()));
        currentRow.setAlignment(Pos.CENTER);

        VBox center = new VBox(8, opponentRow, createArena(), currentRow, createHand());
        center.setAlignment(Pos.CENTER);
        mainLayout.setCenter(center);

        mainLayout.setBottom(createButtonBar());
    }

    // name, deck, life and points of a player
    private VBox createPlayerHud(Player player, boolean isCurrent) {
        Label lblName = new Label(player.getName());
        lblName.getStyleClass().add("hud-player-name");

        Label lblDeck = new Label(player.getDeckTheme() == Theme.HEROES ? "DECK HERÓIS" : "DECK MONSTROS");
        lblDeck.getStyleClass().addAll("badge-deck",
                player.getDeckTheme() == Theme.HEROES ? "badge-hero" : "badge-monster");

        Label lblLife = new Label(String.valueOf(Math.max(0, player.getLife())));
        lblLife.getStyleClass().add("hud-life-value");
        Label lblLifeUnit = new Label("LP");
        lblLifeUnit.getStyleClass().add("caps-subtitle");
        HBox lifeBox = new HBox(3, lblLife, lblLifeUnit);
        lifeBox.setAlignment(Pos.BASELINE_LEFT);

        ProgressBar lifeBar = new ProgressBar(Math.max(0, player.getLife()) / (double) Player.STARTING_LIFE);
        lifeBar.getStyleClass().add("life-bar");
        // the bar turns red when the player has 30% of the life or less
        if (player.getLife() <= Player.STARTING_LIFE * 0.3) {
            lifeBar.getStyleClass().add("life-bar-low");
        }

        Label lblPoints = new Label("PONTOS  " + player.getPoints());
        lblPoints.getStyleClass().add("hud-points");

        // current score = life + points (the same formula of the final score)
        Label lblScore = new Label("PONTUAÇÃO  " + player.calculateFinalScore());
        lblScore.getStyleClass().add("hud-points");

        VBox hud = new VBox(4, lblName, lblDeck, lifeBox, lifeBar, lblPoints, lblScore);
        hud.setMinWidth(170);
        hud.setMaxWidth(170);
        hud.setAlignment(Pos.CENTER_LEFT);
        hud.getStyleClass().add("hud-panel");
        if (isCurrent) {
            // the player who is playing has a highlighted panel
            Label lblTurnBadge = new Label("A JOGAR");
            lblTurnBadge.getStyleClass().add("hud-turn-badge");
            hud.getChildren().add(0, lblTurnBadge);
            hud.getStyleClass().add("hud-current");
        }

        if (isCurrent && player.getPoints() >= GameController.REROLL_COST) {
            Label lblReroll = new Label("Reroll disponível (" + GameController.REROLL_COST + ")");
            lblReroll.getStyleClass().add("hud-hint");
            hud.getChildren().add(lblReroll);
        }
        return hud;
    }

    // the 3 slots of the field of a player
    private HBox createField(Player player, boolean isCurrent) {
        HBox fieldBox = new HBox(12);
        fieldBox.setAlignment(Pos.CENTER);

        Card[] field = player.getField();
        for (int i = 0; i < Player.FIELD_SLOTS; i++) {
            int slot = i;
            Card card = field[i];
            StackPane slotPane = new StackPane();
            slotPane.getStyleClass().add("field-slot");

            if (card == null) {
                if (isCurrent && selectedHandIndex != null && !controller.isSummonedThisTurn()) {
                    slotPane.getStyleClass().add("field-slot-available");
                    slotPane.getChildren().add(createSummonChooser(slot));
                }
            } else {
                boolean isAttacker = card == controller.getCombatAttacker() || card == selectedAttacker;
                boolean isTarget = card == controller.getCombatDefender();
                StackPane cardView = UIComponents.createCard(card, true, false, isAttacker, isTarget);

                if (isCurrent && choosingAttacker && !controller.canCardAttack(card)) {
                    cardView.setOpacity(0.5);
                }
                cardView.setOnMouseClicked(e -> clickFieldCard(card, slot, isCurrent, cardView));
                slotPane.getChildren().add(cardView);
            }
            fieldBox.getChildren().add(slotPane);
        }
        return fieldBox;
    }

    // what happens when a card on the field is clicked
    private void clickFieldCard(Card card, int slot, boolean isCurrent, StackPane cardView) {
        if (controller.isCombatPending()) {
            return;
        }
        if (isCurrent && choosingAttacker) {
            if (!controller.canCardAttack(card)) {
                message = card.getName() + " não pode atacar (está em defesa ou já atacou)";
                render();
                return;
            }
            selectedAttacker = card;
            UIComponents.animateCardAttack(cardView);
            if (opponentFieldIsEmpty()) {
                startCombat(null);
            } else {
                message = "Escolhe o alvo no campo do rival";
                render();
            }
        } else if (isCurrent && selectedHandIndex == null) {
            changeMode(card, slot);
        } else if (!isCurrent && selectedAttacker != null) {
            startCombat(card);
        }
    }

    private void changeMode(Card card, int slot) {
        try {
            controller.changeMode(slot);
            message = card.getName() + " mudou para " + UIComponents.modeName(card.getMode()).toUpperCase();
        } catch (InvalidActionException ex) {
            message = "Não é possível alterar o modo de " + card.getName() + " agora";
        }
        render();
    }

    // buttons to summon the selected card in attack or defense mode
    private VBox createSummonChooser(int slot) {
        Card card = controller.getCurrentPlayer().getHand().get(selectedHandIndex);

        Label lbl = new Label("INVOCAR COMO");
        lbl.getStyleClass().add("caps-subtitle");
        lbl.setStyle("-fx-font-size: 10px;");

        Button btnAttack = createModeButton("ATAQUE", card.getAttack(), true);
        btnAttack.setOnAction(e -> summon(slot, Mode.ATTACK));

        Button btnDefense = createModeButton("DEFESA", card.getDefense(), false);
        btnDefense.setOnAction(e -> summon(slot, Mode.DEFENSE));

        VBox box = new VBox(8, lbl, btnAttack, btnDefense);
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.getStyleClass().add("summon-chooser");
        StackPane.setAlignment(box, Pos.CENTER);
        return box;
    }

    // button with the name of the mode on the left and the value on the right
    private Button createModeButton(String name, int value, boolean attack) {
        Label lblName = new Label(name);
        lblName.getStyleClass().add("mode-button-name");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        Label lblValue = new Label(String.valueOf(value));
        lblValue.getStyleClass().add("mode-button-value");

        HBox content = new HBox(10, lblName, space, lblValue);
        content.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(content);
        button.setPrefWidth(140);
        content.prefWidthProperty().bind(button.widthProperty().subtract(28));
        button.getStyleClass().add(attack ? "mode-button-attack" : "mode-button-defense");
        return button;
    }

    private void summon(int slot, Mode mode) {
        try {
            String name = controller.getCurrentPlayer().getHand().get(selectedHandIndex).getName();
            controller.summonCard(selectedHandIndex, slot, mode);
            message = name + " invocado em " + UIComponents.modeName(mode).toUpperCase();
        } catch (InvalidActionException ex) {
            message = "Não é possível invocar essa carta nesse slot";
        }
        selectedHandIndex = null;
        render();
    }

    // dice and power of the combat, and the message of the game
    private HBox createArena() {
        HBox arena = new HBox(12);
        arena.setAlignment(Pos.CENTER);
        arena.setMinHeight(Region.USE_PREF_SIZE);

        if (controller.isCombatPending()) {
            Card attacker = controller.getCombatAttacker();
            arena.getChildren().add(createDiceBlock(controller.getCurrentPlayer(), attacker, true,
                    controller.getAttackerRoll(), controller.getAttackerPower()));

            Card defender = controller.getCombatDefender();
            if (defender != null) {
                Label lblVs = new Label("VS");
                lblVs.getStyleClass().add("caps-subtitle");
                arena.getChildren().addAll(lblVs, createDiceBlock(controller.getOpponent(), defender, false,
                        controller.getDefenderRoll(), controller.getDefenderPower()));
            }
        }

        Label lblMessage = new Label(message);
        lblMessage.getStyleClass().add("arena-status-pill");
        arena.getChildren().add(lblMessage);
        return arena;
    }

    // dice of one side of the combat, with the name of the player and of the card
    private HBox createDiceBlock(Player player, Card card, boolean attacker, int roll, int power) {
        String role = attacker ? "ATACA" : "DEFENDE";
        Label lblPlayer = new Label(player.getName().toUpperCase() + " - " + role);
        lblPlayer.getStyleClass().add(attacker ? "dice-owner-attacker" : "dice-owner-defender");

        Label lblCard = new Label(card.getName() + " (" + (card.getMode() == Mode.ATTACK ? "ATQ " : "DEF ")
                + card.currentValue() + ")");
        lblCard.getStyleClass().add("secondary-text");
        lblCard.setStyle("-fx-font-size: 10px;");
        VBox names = new VBox(1, lblPlayer, lblCard);
        names.setAlignment(Pos.CENTER_LEFT);

        StackPane diceView = UIComponents.createDice(roll, 30);
        UIComponents.animateDiceRoll(diceView);
        Label lblPower = new Label(card.currentValue() + " × " + roll + " = " + power);
        lblPower.getStyleClass().add("dice-power");

        HBox block = new HBox(10, diceView, names, lblPower);
        block.setAlignment(Pos.CENTER);
        block.setMinHeight(Region.USE_PREF_SIZE);
        block.getStyleClass().add(attacker ? "dice-block-attacker" : "dice-block-defender");
        return block;
    }

    // cards in the hand of the current player
    private HBox createHand() {
        HBox handBox = new HBox(10);
        handBox.setAlignment(Pos.CENTER);
        handBox.setMinHeight(152);

        Player current = controller.getCurrentPlayer();
        for (int i = 0; i < current.getHand().size(); i++) {
            int index = i;
            Card card = current.getHand().get(i);
            boolean selected = selectedHandIndex != null && selectedHandIndex == index;

            StackPane cardView = UIComponents.createCard(card, false, selected, false, false);
            UIComponents.animateCardEntry(cardView);
            cardView.setOnMouseClicked(e -> clickHandCard(card, index, selected));
            handBox.getChildren().add(cardView);
        }
        return handBox;
    }

    private void clickHandCard(Card card, int index, boolean selected) {
        if (controller.isCombatPending() || choosingAttacker) {
            return;
        }
        if (controller.isSummonedThisTurn()) {
            selectedHandIndex = null;
            message = "Já invocaste 1 carta neste turno";
        } else if (selected) {
            selectedHandIndex = null;
            message = "Seleciona uma carta da mão ou inicia um ataque";
        } else {
            selectedHandIndex = index;
            message = card.getName() + " - escolhe um slot livre";
        }
        render();
    }

    // buttons of the turn: buy, reroll, attack, end turn and give up
    private HBox createButtonBar() {
        Player current = controller.getCurrentPlayer();
        boolean combat = controller.isCombatPending();
        int buyCost = controller.getDifficulty().getBuyCost();

        boolean canBuy = !current.isBoughtThisTurn()
                && current.getPoints() >= buyCost
                && current.getDeck().size() > 0
                && !combat;
        String buyText;
        if (current.isBoughtThisTurn()) {
            buyText = "COMPRAR CARTA  feito neste turno";
        } else {
            buyText = "COMPRAR CARTA  " + buyCost + " pts";
        }
        Button btnBuy = new Button(buyText);
        btnBuy.getStyleClass().add(canBuy ? "btn-primary" : "btn-secondary");
        btnBuy.setDisable(!canBuy);
        btnBuy.setOnAction(e -> buyCard());

        boolean canReroll = combat && current.getPoints() >= GameController.REROLL_COST;
        Button btnReroll = new Button("REROLL  " + GameController.REROLL_COST + " pts");
        btnReroll.getStyleClass().add(canReroll ? "btn-primary" : "btn-secondary");
        btnReroll.setDisable(!canReroll);
        btnReroll.setOnAction(e -> reroll());

        Button btnAction;
        if (combat) {
            btnAction = new Button("CONTINUAR");
            btnAction.getStyleClass().add("btn-primary");
            btnAction.setOnAction(e -> resolveCombat());
        } else if (choosingAttacker) {
            btnAction = new Button("CANCELAR ATAQUE");
            btnAction.getStyleClass().add("btn-secondary");
            btnAction.setOnAction(e -> {
                choosingAttacker = false;
                selectedAttacker = null;
                message = "Ataque cancelado";
                render();
            });
        } else {
            btnAction = new Button("ATACAR");
            btnAction.getStyleClass().add("btn-secondary");
            btnAction.setDisable(!controller.hasCardToAttack());
            btnAction.setOnAction(e -> {
                selectedHandIndex = null;
                choosingAttacker = true;
                message = "Escolhe uma carta em ATAQUE que ainda não tenha atacado neste turno";
                render();
            });
        }

        Button btnEndTurn = new Button("TERMINAR TURNO");
        btnEndTurn.getStyleClass().add("btn-secondary");
        btnEndTurn.setDisable(combat);
        btnEndTurn.setOnAction(e -> endTurn());

        Button btnGiveUp = new Button("DESISTIR");
        btnGiveUp.getStyleClass().add("btn-danger");
        btnGiveUp.setOnAction(e -> showGiveUp());

        Button btnHelp = new Button("AJUDA");
        btnHelp.getStyleClass().add("btn-secondary");
        btnHelp.setOnAction(e -> showHelp());

        HBox bar = new HBox(8, btnBuy, btnReroll, btnAction, btnEndTurn, btnHelp, btnGiveUp);
        bar.setAlignment(Pos.CENTER);
        // smaller text, so the six buttons fit in the window
        for (Node button : bar.getChildren()) {
            button.getStyleClass().add("btn-compact");
        }
        return bar;
    }

    // text added to the message only when the player has points for a reroll
    private String rerollHint() {
        if (controller.getCurrentPlayer().getPoints() >= GameController.REROLL_COST) {
            return " - podes fazer reroll";
        }
        return "";
    }

    private void buyCard() {
        try {
            controller.buyCard();
            message = "Carta comprada (-" + controller.getDifficulty().getBuyCost() + " pontos)";
        } catch (NotEnoughPointsException ex) {
            message = "Pontos insuficientes para comprar (precisas de "
                    + controller.getDifficulty().getBuyCost() + " pts)";
        } catch (InvalidActionException ex) {
            if (controller.getCurrentPlayer().isBoughtThisTurn()) {
                message = "Já compraste 1 carta neste turno";
            } else {
                message = "Não há mais cartas no baralho";
            }
        }
        render();
    }

    private void startCombat(Card defender) {
        try {
            controller.startCombat(selectedAttacker, defender);
            if (defender == null) {
                message = "Ataque direto" + rerollHint();
            } else {
                message = "Dados lançados" + rerollHint();
            }
        } catch (InvalidActionException ex) {
            message = "Esse ataque não é permitido";
            selectedAttacker = null;
        }
        choosingAttacker = false;
        render();
    }

    private void reroll() {
        try {
            int roll = controller.applyReroll(controller.getCurrentPlayer());
            message = "Reroll - novo dado " + roll + " (" + controller.getAttackerPower() + "), gastaste "
                    + GameController.REROLL_COST + " pts";
        } catch (NotEnoughPointsException ex) {
            message = "Pontos insuficientes para reroll (precisas de " + GameController.REROLL_COST + " pts)";
        } catch (InvalidActionException ex) {
            message = "Só podes fazer reroll depois de lançar os dados";
        }
        render();
    }

    private void resolveCombat() {
        Card attacker = controller.getCombatAttacker();
        Card defender = controller.getCombatDefender();
        int attackPower = controller.getAttackerPower();
        int defensePower = controller.getDefenderPower();
        Player current = controller.getCurrentPlayer();
        Player opponent = controller.getOpponent();
        int oldMaxScore = controller.getMaxScore();

        try {
            controller.resolveCombat(attacker, defender);
        } catch (InvalidActionException ex) {
            message = "Não foi possível resolver o combate";
            render();
            return;
        }

        if (defender == null) {
            message = "Campo vazio - dano direto de " + attackPower + " LP";
        } else if (attackPower > defensePower) {
            if (defender.getMode() == Mode.ATTACK) {
                message = "Carta atacada destruída, o rival perde " + (attackPower - defensePower) + " LP - +"
                        + GameController.POINTS_PER_VICTORY + " pontos";
            } else {
                message = "Carta atacada destruída - estava em DEFESA, sem dano - +"
                        + GameController.POINTS_PER_VICTORY + " pontos";
            }
        } else if (defensePower > attackPower) {
            if (defender.getMode() == Mode.ATTACK) {
                message = "Atacante destruído, perdes " + (defensePower - attackPower) + " LP";
            } else {
                message = "Ataque bloqueado pela DEFESA - a tua carta sobrevive, perdes "
                        + (defensePower - attackPower) + " LP";
            }
        } else {
            message = "Empate - ambas as cartas foram destruídas";
        }
        selectedAttacker = null;

        if (controller.isGameOver()) {
            Player loser;
            if (controller.getWinner() == current) {
                loser = opponent;
            } else {
                loser = current;
            }
            navigator.goToGameOver(loser.getName() + " ficou sem vida (0 LP)", oldMaxScore);
            return;
        }
        render();
    }

    private void endTurn() {
        int oldMaxScore = controller.getMaxScore();
        try {
            controller.executeTurn(controller.getCurrentPlayer(), controller.getOpponent());
        } catch (InvalidActionException ex) {
            message = "Termina o combate antes de acabar o turno";
            render();
            return;
        }
        if (controller.isGameOver()) {
            // nobody can attack again, so the highest score wins
            navigator.goToGameOver("Já ninguém pode atacar - vence a maior pontuação ("
                    + controller.getPlayer1().calculateFinalScore() + " contra "
                    + controller.getPlayer2().calculateFinalScore() + ")", oldMaxScore);
            return;
        }
        selectedHandIndex = null;
        choosingAttacker = false;
        selectedAttacker = null;
        message = "Início do turno - +5 pontos - 1 compra e 1 invocação por turno";
        render();
        showPassKeyboard();
    }

    private boolean opponentFieldIsEmpty() {
        for (Card card : controller.getOpponent().getField()) {
            if (card != null) {
                return false;
            }
        }
        return true;
    }

    // screen that hides the board while the players change places
    private void showPassKeyboard() {
        Player current = controller.getCurrentPlayer();
        Player opponent = controller.getOpponent();

        StackPane back1 = UIComponents.createCardBack(84, 116);
        back1.setRotate(-6);
        StackPane back2 = UIComponents.createCardBack(84, 116);
        back2.setRotate(6);
        HBox topCards = new HBox(12, back1, back2);
        topCards.setAlignment(Pos.CENTER);

        Label lblInfo = new Label("TURNO " + turnNumber() + " - "
                + UIComponents.difficultyName(controller.getDifficulty()).toUpperCase());
        lblInfo.getStyleClass().add("caps-subtitle");

        Label lblName = new Label(current.getName());
        lblName.getStyleClass().add("section-title");

        Label lblWarning = new Label("Passa o teclado a " + current.getName() + ".\n"
                + opponent.getName() + " não deve ver a mão.");
        lblWarning.getStyleClass().add("secondary-text");
        lblWarning.setStyle("-fx-text-alignment: center;");

        Label lblGain = new Label("+" + Player.POINTS_PER_TURN + " PONTOS");
        lblGain.getStyleClass().add("arena-status-pill");
        Label lblTotal = new Label("PONTOS: " + current.getPoints());
        lblTotal.getStyleClass().add("arena-status-pill");
        HBox pills = new HBox(12, lblGain, lblTotal);
        pills.setAlignment(Pos.CENTER);

        Button btnContinue = new Button("CONTINUAR");
        btnContinue.getStyleClass().add("btn-primary");
        btnContinue.setOnAction(e -> modalLayer.setVisible(false));

        VBox overlay = new VBox(14, topCards, lblInfo, lblName, lblWarning, pills, btnContinue);
        overlay.getStyleClass().add("pass-overlay");
        overlay.setAlignment(Pos.CENTER);
        modalLayer.getChildren().setAll(overlay);
        modalLayer.setVisible(true);
    }

    // shows the rules over the board, without leaving the game
    private void showHelp() {
        Label title = new Label("Como jogar");
        title.getStyleClass().add("section-title");

        ScrollPane scroll = new ScrollPane(HowToPlayView.createRulesGrid());
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("transparent-scroll");
        scroll.setPrefViewportHeight(300);
        scroll.setMinHeight(0);

        Button btnBack = new Button("VOLTAR AO JOGO");
        btnBack.getStyleClass().add("btn-primary");
        btnBack.setOnAction(e -> modalLayer.setVisible(false));

        VBox box = new VBox(14, title, scroll, btnBack);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20, 40, 20, 40));
        VBox.setVgrow(scroll, Priority.ALWAYS);
        box.setMinHeight(0);

        StackPane overlay = new StackPane(box);
        overlay.setMinHeight(0);
        overlay.getStyleClass().add("help-overlay");
        modalLayer.getChildren().setAll(overlay);
        modalLayer.setVisible(true);
    }

    // asks if the player really wants to give up
    private void showGiveUp() {
        Player current = controller.getCurrentPlayer();
        Player opponent = controller.getOpponent();

        Label lblTitle = new Label("Desistir da partida?");
        lblTitle.getStyleClass().add("card-title");
        lblTitle.setStyle("-fx-font-size: 20px;");

        Label lblText = new Label("Se desistires, " + opponent.getName()
                + " vence o duelo.\nEsta ação não pode ser desfeita.");
        lblText.getStyleClass().add("secondary-text");
        lblText.setStyle("-fx-text-alignment: center;");

        Button btnStay = new Button("CONTINUAR A JOGAR");
        btnStay.getStyleClass().add("btn-secondary");
        btnStay.setOnAction(e -> modalLayer.setVisible(false));

        Button btnGiveUp = new Button("DESISTIR");
        btnGiveUp.getStyleClass().add("btn-danger");
        btnGiveUp.setOnAction(e -> {
            int oldMaxScore = controller.getMaxScore();
            controller.giveUp(current);
            modalLayer.setVisible(false);
            navigator.goToGameOver(current.getName() + " desistiu da partida", oldMaxScore);
        });

        btnStay.setMinWidth(Region.USE_PREF_SIZE);
        btnGiveUp.setMinWidth(Region.USE_PREF_SIZE);
        HBox buttons = new HBox(12, btnStay, btnGiveUp);
        buttons.setAlignment(Pos.CENTER);

        VBox box = new VBox(18, lblTitle, lblText, buttons);
        box.getStyleClass().add("modal-box");
        box.setMinWidth(460);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setAlignment(Pos.CENTER);

        StackPane overlay = new StackPane(box);
        overlay.getStyleClass().add("overlay-background");
        modalLayer.getChildren().setAll(overlay);
        modalLayer.setVisible(true);
    }
}
