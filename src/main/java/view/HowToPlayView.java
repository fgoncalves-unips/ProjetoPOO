package view;

import controller.GameController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import model.Player;

/**
 * Help screen with a summary of the rules of the game.
 */
public class HowToPlayView extends BorderPane {

    /**
     * Creates the help screen.
     *
     * @param navigator navigator used to change screens
     * @param fromMenu  true if the screen was opened from the main menu,
     *                  false if it was opened from the setup of the duel
     */
    public HowToPlayView(Navigator navigator, boolean fromMenu) {
        setPadding(new Insets(22, 48, 22, 48));

        Label lblHelp = new Label("AJUDA");
        lblHelp.getStyleClass().add("caps-subtitle");
        Label title = new Label("Como jogar");
        title.getStyleClass().add("section-title");

        VBox top = new VBox(4, lblHelp, title);
        top.setAlignment(Pos.CENTER);
        top.setPadding(new Insets(0, 0, 12, 0));
        setTop(top);

        ScrollPane scroll = new ScrollPane(createRulesGrid());
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("transparent-scroll");
        setCenter(scroll);

        Button btnBack;
        if (fromMenu) {
            btnBack = new Button("VOLTAR AO MENU");
            btnBack.setOnAction(e -> navigator.goToMainMenu());
        } else {
            btnBack = new Button("VOLTAR");
            btnBack.setOnAction(e -> navigator.goToDuelSetup());
        }
        btnBack.getStyleClass().add("btn-primary");
        BorderPane.setAlignment(btnBack, Pos.CENTER);
        BorderPane.setMargin(btnBack, new Insets(12, 0, 0, 0));
        setBottom(btnBack);
    }

    /**
     * Creates the grid with the 9 rules of the game. It is also used by the board,
     * to show the rules during a match.
     *
     * @return grid with the rules
     */
    public static GridPane createRulesGrid() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(18);
        grid.setVgap(16);

        grid.add(createRule(1, "Objetivo",
                "Duelo de 2 jogadores no mesmo computador. Cada um começa com " + Player.STARTING_LIFE
                        + " de vida (LP). Ganha quem deixar o rival sem vida. Se já ninguém puder atacar, "
                        + "ganha a maior pontuação."), 0, 0);
        grid.add(createRule(2, "Um turno",
                "Começas com " + GameController.STARTING_HAND + " cartas na mão. Em cada turno ganhas +"
                        + Player.POINTS_PER_TURN + " pontos, podes comprar 1 carta e invocar 1 carta, "
                        + "em ataque ou em defesa."), 1, 0);
        grid.add(createRule(3, "Poder = valor × dado",
                "Cada lado lança um dado de 6 faces. O valor da carta (ATQ em ataque, DEF em defesa) "
                        + "multiplica o resultado."), 2, 0);
        grid.add(createRule(4, "Combate",
                "Só cartas em ataque atacam, uma vez por turno, e ninguém ataca no seu 1.º turno. "
                        + "O maior poder destrói o outro; empate destrói ambos."), 0, 1);
        grid.add(createRule(5, "Perder vida",
                "Campo do rival vazio: dano direto igual ao poder. Carta em ataque destruída tira vida "
                        + "igual ao seu valor. Em defesa, não tira vida."), 1, 1);
        grid.add(createRule(6, "Pontos",
                "+" + Player.POINTS_PER_TURN + " por turno e +" + GameController.POINTS_PER_VICTORY
                        + " por cada carta do rival destruída. Servem para comprar cartas e fazer reroll."), 2, 1);
        grid.add(createRule(7, "Reroll",
                "Depois de lançados os dados, o atacante pode gastar " + GameController.REROLL_COST
                        + " pontos para lançar o seu dado outra vez."), 0, 2);
        grid.add(createRule(8, "Dificuldades",
                "Fácil, Normal e Difícil mudam o custo de comprar (5, 10 ou 15 pontos), "
                        + "quando se pode mudar o modo e quando se pode atacar."), 1, 2);
        grid.add(createRule(9, "Pontuação",
                "Pontuação = vida restante + pontos. No fim, a do vencedor é registada e a maior "
                        + "aparece como pontuação máxima."), 2, 2);
        return grid;
    }

    private static VBox createRule(int number, String title, String text) {
        Label badge = new Label(String.valueOf(number));
        badge.getStyleClass().add("rule-number-badge");

        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("card-title");
        lblTitle.setStyle("-fx-font-size: 19px;");

        Label lblText = new Label(text);
        lblText.getStyleClass().add("secondary-text");
        lblText.setWrapText(true);

        VBox card = new VBox(8, badge, lblTitle, lblText);
        card.getStyleClass().add("panel-card");
        card.setPrefWidth(350);
        card.setMinHeight(150);
        return card;
    }
}
