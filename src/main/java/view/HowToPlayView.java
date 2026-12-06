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
     * Creates the grid with the 6 rules of the game, in the order they happen in a duel.
     * It is also used by the board,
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
                "Duelo de 2 jogadores no mesmo computador.",
                "Cada jogador começa com " + Player.STARTING_LIFE + " LP (pontos de vida).",
                "Ganha quem deixar o rival com 0 LP.",
                "Se já nenhum jogador puder atacar, ganha quem tiver a maior pontuação."), 0, 0);
        grid.add(createRule(2, "Preparação",
                "Antes do duelo, cada jogador escolhe o nome e o baralho.",
                "Há 2 baralhos de 5 cartas: Heróis e Monstros.",
                "Cada jogador começa com " + GameController.STARTING_HAND + " cartas na mão e 0 pontos.",
                "Por fim, escolhem a dificuldade, que muda algumas regras."), 1, 0);
        grid.add(createRule(3, "As cartas",
                "Cada carta tem dois valores:",
                "ATQ (ataque): usado quando a carta está em modo ataque.",
                "DEF (defesa): usado quando a carta está em modo defesa.",
                "Só as cartas em modo ataque podem atacar.",
                "Uma carta em defesa protege a tua vida: se for destruída, não perdes LP. "
                        + "Se ganhar o combate, bloqueia o ataque."), 2, 0);
        grid.add(createRule(4, "O teu turno",
                "Passo a passo:",
                "1. Ganhas +" + Player.POINTS_PER_TURN + " pontos.",
                "2. Podes comprar 1 carta do baralho (o preço depende da dificuldade).",
                "3. Podes invocar 1 carta da mão para um dos " + Player.FIELD_SLOTS
                        + " lugares do campo, em ataque ou em defesa.",
                "4. Podes mudar o modo das tuas cartas, se a dificuldade deixar.",
                "5. Atacas com as cartas em modo ataque, uma vez cada. Ninguém ataca no 1.º turno.",
                "6. Terminas o turno e joga o rival."), 0, 1);
        grid.add(createRule(5, "Combate",
                "Cada lado lança um dado de 6 faces. Poder = valor da carta × dado.",
                "Exemplo: ATQ 7 × dado 4 = 28 contra ATQ 5 × dado 3 = 15. Ganha o atacante "
                        + "e o rival perde 28 - 15 = 13 LP.",
                "Ganhas: a carta do rival é destruída. Se estava em ataque, o rival perde LP igual "
                        + "à diferença dos poderes. Em defesa, não perde LP. Ganhas +"
                        + GameController.POINTS_PER_VICTORY + " pontos.",
                "Perdes: perdes LP igual à diferença dos poderes. Contra uma carta em ataque, "
                        + "a tua carta é destruída. Contra uma carta em defesa, o ataque é bloqueado "
                        + "e a tua carta sobrevive.",
                "Empate: as duas cartas são destruídas e ninguém perde LP.",
                "Campo do rival vazio: o rival perde LP igual ao teu poder.",
                "Reroll: depois de ver os dados, podes pagar " + GameController.REROLL_COST
                        + " pontos para lançar o teu dado outra vez."), 1, 1);
        grid.add(createRule(6, "Pontos e pontuação",
                "Os pontos servem para comprar cartas e fazer reroll.",
                "+" + Player.POINTS_PER_TURN + " pontos no início de cada turno.",
                "+" + GameController.POINTS_PER_VICTORY + " pontos por cada carta do rival que destruíres.",
                "Pontuação final = LP restantes + pontos.",
                "A pontuação do vencedor fica guardada e a maior aparece como pontuação máxima."), 2, 1);
        return grid;
    }

    /**
     * Creates the card of one rule: a number, a title, a short introduction
     * and a list of lines. Lines that do not start with a number get a "-" in front.
     *
     * @param number number of the rule
     * @param title  title of the rule
     * @param intro  first sentence of the rule
     * @param lines  details of the rule
     * @return card with the rule
     */
    private static VBox createRule(int number, String title, String intro, String... lines) {
        Label badge = new Label(String.valueOf(number));
        badge.getStyleClass().add("rule-number-badge");

        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("card-title");
        lblTitle.setStyle("-fx-font-size: 19px;");

        Label lblIntro = new Label(intro);
        lblIntro.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #e3f0ea;");
        lblIntro.setWrapText(true);

        VBox list = new VBox(5);
        for (String line : lines) {
            String text = line;
            if (!Character.isDigit(line.charAt(0))) {
                text = "- " + line;
            }
            Label lblLine = new Label(text);
            lblLine.getStyleClass().add("secondary-text");
            lblLine.setWrapText(true);
            list.getChildren().add(lblLine);
        }

        VBox card = new VBox(8, badge, lblTitle, lblIntro, list);
        card.getStyleClass().add("panel-card");
        card.setPrefWidth(350);
        card.setMinHeight(150);
        return card;
    }
}
