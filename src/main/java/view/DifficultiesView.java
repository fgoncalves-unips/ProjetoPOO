package view;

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

/**
 * Screen that explains the three difficulty levels and lets the player choose one.
 */
public class DifficultiesView extends BorderPane {

    private Difficulty selected;
    private HBox cardsRow;

    /**
     * Creates the screen of the difficulties.
     *
     * @param navigator navigator used to change screens
     */
    public DifficultiesView(view.Navigator navigator) {
        this.selected = navigator.getController().getDifficulty();
        setPadding(new Insets(40, 60, 40, 60));

        Label lblMenu = new Label("MENU");
        lblMenu.getStyleClass().add("caps-subtitle");
        Label title = new Label("Dificuldades");
        title.getStyleClass().add("section-title");

        VBox top = new VBox(4, lblMenu, title);
        top.setAlignment(Pos.CENTER);
        setTop(top);

        cardsRow = new HBox(24);
        cardsRow.setAlignment(Pos.CENTER);
        showCards();
        setCenter(cardsRow);

        Button btnBack = new Button("VOLTAR");
        btnBack.getStyleClass().add("btn-secondary");
        btnBack.setMinWidth(190);
        btnBack.setOnAction(e -> navigator.goToMainMenu());

        Button btnConfirm = new Button("CONFIRMAR");
        btnConfirm.getStyleClass().add("btn-primary");
        btnConfirm.setMinWidth(190);
        btnConfirm.setOnAction(e -> {
            navigator.getController().setDifficulty(selected);
            navigator.goToMainMenu();
        });

        HBox bottom = new HBox(18, btnBack, btnConfirm);
        bottom.setAlignment(Pos.CENTER);
        setBottom(bottom);
    }

    // draws the three cards again, to show which one is selected
    private void showCards() {
        cardsRow.getChildren().setAll(
                createDifficultyCard(Difficulty.EASY, "Fácil",
                        "Livre, em qualquer turno", "Todos os turnos, exceto o 1.º"),
                createDifficultyCard(Difficulty.NORMAL, "Normal",
                        "Só a cada 2 turnos da carta", "Todos os turnos, exceto o 1.º"),
                createDifficultyCard(Difficulty.HARD, "Difícil",
                        "Proibido alterar depois de jogar", "Apenas nos turnos pares do jogador"));
    }

    private StackPane createDifficultyCard(Difficulty difficulty, String name, String modeRule, String attackRule) {
        boolean active = selected == difficulty;

        Label lblName = new Label(name);
        lblName.getStyleClass().add("card-title");
        Label lblSub = new Label("COMPRA DE CARTA - " + difficulty.getBuyCost() + " PONTOS");
        lblSub.getStyleClass().add("caps-subtitle");

        VBox header = new VBox(4, lblName, lblSub);
        header.setPadding(new Insets(4, 0, 8, 0));

        VBox card = new VBox(14,
                header,
                createInfoBlock("MODO ATAQUE / DEFESA", modeRule),
                createDivider(),
                createInfoBlock("PERMISSÃO DE ATAQUE", attackRule),
                createDivider(),
                createInfoBlock("CUSTO", difficulty.getBuyCost() + " pontos por carta"));
        card.setMinSize(330, 380);
        card.setMaxSize(330, 380);
        card.getStyleClass().add(active ? "panel-card-selected" : "panel-card");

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

    private VBox createInfoBlock(String label, String value) {
        Label lblLabel = new Label(label);
        lblLabel.getStyleClass().add("caps-subtitle");
        lblLabel.setStyle("-fx-font-size: 9px;");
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
