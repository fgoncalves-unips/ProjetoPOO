package view;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import model.Card;
import model.Difficulty;
import model.Mode;
import model.Theme;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Graphic pieces used in several screens: cards, dice, the deck pile and small animations.
 * All methods are static, so this class is never instantiated.
 */
public final class UIComponents {

    // images already loaded, so the same file is not read again every time the board is drawn
    private static Map<String, Image> imageCache = new HashMap<>();

    private UIComponents() {
    }

    /**
     * Returns the image of a card, from the folder images/cards/heroes or images/cards/monsters.
     * The name of the file is the name of the card in lower case, with "_" instead of spaces
     * (for example "Benji The Third" is benji_the_third.jpg).
     *
     * @param card card to show
     * @return the image, or null if there is no image for the card
     */
    public static Image loadCardImage(Card card) {
        String fileName = card.getName().toLowerCase().trim().replace(' ', '_');
        String folder;
        if (card.getTheme() == Theme.HEROES) {
            folder = "/images/cards/heroes/";
        } else {
            folder = "/images/cards/monsters/";
        }

        if (imageCache.containsKey(fileName)) {
            return imageCache.get(fileName);
        }

        URL url = UIComponents.class.getResource(folder + fileName + ".jpg");
        if (url == null) {
            url = UIComponents.class.getResource(folder + fileName + ".png");
        }
        Image image = null;
        if (url != null) {
            // the images are big, so they are loaded already resized
            image = new Image(url.toExternalForm(), 300, 0, true, true);
            if (image.isError()) {
                image = null;
            }
        }
        imageCache.put(fileName, image);
        return image;
    }

    /**
     * Animation of the dice when it is rolled: it grows and turns a little.
     *
     * @param diceNode node of the dice
     */
    public static void animateDiceRoll(Node diceNode) {
        diceNode.setScaleX(0.65);
        diceNode.setScaleY(0.65);
        diceNode.setRotate(-25);

        ScaleTransition scale = new ScaleTransition(Duration.millis(260), diceNode);
        scale.setFromX(0.65);
        scale.setFromY(0.65);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setInterpolator(Interpolator.EASE_OUT);

        RotateTransition rotate = new RotateTransition(Duration.millis(260), diceNode);
        rotate.setFromAngle(-25);
        rotate.setToAngle(0);
        rotate.setInterpolator(Interpolator.EASE_OUT);

        new ParallelTransition(scale, rotate).play();
    }

    /**
     * Animation of a card that appears in the hand (fade in and grow).
     *
     * @param cardNode node of the card
     */
    public static void animateCardEntry(Node cardNode) {
        cardNode.setOpacity(0.0);
        cardNode.setScaleX(0.92);
        cardNode.setScaleY(0.92);

        FadeTransition fade = new FadeTransition(Duration.millis(220), cardNode);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(220), cardNode);
        scale.setFromX(0.92);
        scale.setFromY(0.92);
        scale.setToX(1.0);
        scale.setToY(1.0);

        new ParallelTransition(fade, scale).play();
    }

    /**
     * Animation of a card that attacks: it moves a little and comes back.
     *
     * @param cardNode node of the card
     */
    public static void animateCardAttack(Node cardNode) {
        TranslateTransition move = new TranslateTransition(Duration.millis(180), cardNode);
        move.setFromY(0);
        move.setToY(-14);
        move.setAutoReverse(true);
        move.setCycleCount(2);
        move.play();
    }

    /**
     * Creates the face of a dice with the dots of the given value.
     *
     * @param value value of the dice (1 to 6)
     * @param size  width and height of the dice
     * @return node of the dice
     */
    public static StackPane createDice(int value, double size) {
        StackPane dice = new StackPane();
        dice.getStyleClass().add("dice-face");
        dice.setMinSize(size, size);
        dice.setMaxSize(size, size);

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(size * 0.16);
        grid.setVgap(size * 0.16);

        double radius = size * 0.085;
        boolean[][] dots = diceDots(value);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                Circle dot = new Circle(radius);
                dot.getStyleClass().add("dice-dot");
                dot.setVisible(dots[row][col]);
                grid.add(dot, col, row);
            }
        }
        dice.getChildren().add(grid);
        return dice;
    }

    // positions of the dots (3x3 grid) for each value of the dice
    private static boolean[][] diceDots(int value) {
        boolean[][] dots = new boolean[3][3];
        if (value == 1 || value == 3 || value == 5) {
            dots[1][1] = true;
        }
        if (value >= 2) {
            dots[0][2] = true;
            dots[2][0] = true;
        }
        if (value >= 4) {
            dots[0][0] = true;
            dots[2][2] = true;
        }
        if (value == 6) {
            dots[1][0] = true;
            dots[1][2] = true;
        }
        return dots;
    }

    /**
     * Creates the back of a card (used for hidden cards and for the deck).
     *
     * @param width  width of the card
     * @param height height of the card
     * @return node of the back of the card
     */
    public static StackPane createCardBack(double width, double height) {
        StackPane back = new StackPane();
        back.getStyleClass().add("card-back");
        back.setMinSize(width, height);
        back.setMaxSize(width, height);

        Pane pattern = new Pane();
        pattern.setClip(new Rectangle(width - 4, height - 4));
        for (double i = -height; i < width + height; i += 10) {
            Line line = new Line(i, 0, i + height, height);
            line.setStroke(Color.rgb(212, 169, 79, 0.10));
            line.setStrokeWidth(3);
            // a second line crosses the first one, to make a diamond pattern
            Line cross = new Line(i + height, 0, i, height);
            cross.setStroke(Color.rgb(212, 169, 79, 0.10));
            cross.setStrokeWidth(3);
            pattern.getChildren().addAll(line, cross);
        }
        back.getChildren().add(pattern);
        return back;
    }

    /**
     * Creates the pile of the deck with the number of cards left.
     *
     * @param cardsLeft number of cards in the deck
     * @return node of the deck pile
     */
    public static StackPane createDeckPile(int cardsLeft) {
        StackPane pile = new StackPane();
        pile.setMinSize(72, 98);
        pile.setMaxSize(72, 98);

        for (int i = 2; i >= 1; i--) {
            StackPane layer = createCardBack(64, 88);
            layer.setTranslateX(i * 3);
            layer.setTranslateY(i * 3);
            layer.setOpacity(0.75);
            pile.getChildren().add(layer);
        }

        StackPane top = createCardBack(64, 88);
        Label lblCount = new Label(String.valueOf(cardsLeft));
        lblCount.getStyleClass().add("deck-count");
        top.getChildren().add(lblCount);
        pile.getChildren().add(top);
        return pile;
    }

    /**
     * Creates a card with its image and its ATK/DEF values.
     * On the field, a card in defense mode is shown sideways.
     *
     * @param card         card to show
     * @param onField      true if the card is on the field
     * @param selectedHand true if the card is selected in the hand
     * @param attacker     true if the card is the attacker of the current combat
     * @param target       true if the card is the target of the current combat
     * @return node of the card
     */
    public static StackPane createCard(Card card, boolean onField, boolean selectedHand,
                                       boolean attacker, boolean target) {
        double width = 96;
        double height = 132;

        StackPane wrapper = new StackPane();
        wrapper.setMinSize(128, 158);
        wrapper.setMaxSize(128, 158);

        StackPane cardBox = new StackPane();
        cardBox.getStyleClass().add("card-container");
        // the colour of the frame shows the theme of the card
        if (card.getTheme() == Theme.HEROES) {
            cardBox.getStyleClass().add("card-hero");
        } else {
            cardBox.getStyleClass().add("card-monster");
        }
        cardBox.setMinSize(width, height);
        cardBox.setMaxSize(width, height);

        if (selectedHand) {
            cardBox.getStyleClass().add("card-selected-hand");
        }
        if (attacker) {
            cardBox.getStyleClass().add("card-attacker");
        }
        if (target) {
            cardBox.getStyleClass().add("card-target");
        }

        Pane art = createCardArt(card, width - 4, height - 4);
        Rectangle clip = new Rectangle(width - 4, height - 4);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        art.setClip(clip);

        boolean attackActive = !onField || card.getMode() == Mode.ATTACK;
        boolean defenseActive = onField && card.getMode() == Mode.DEFENSE;

        HBox statsRow = new HBox(5,
                createStatBox("ATQ", card.getAttack(), attackActive),
                createStatBox("DEF", card.getDefense(), defenseActive));
        statsRow.setAlignment(Pos.BOTTOM_CENTER);
        statsRow.setMaxHeight(Region.USE_PREF_SIZE);
        statsRow.setPadding(new Insets(0, 4, 6, 4));
        StackPane.setAlignment(statsRow, Pos.BOTTOM_CENTER);

        cardBox.getChildren().addAll(art, statsRow);

        if (onField && card.getMode() == Mode.DEFENSE) {
            cardBox.setRotate(-90);
        }

        wrapper.getChildren().add(cardBox);
        Tooltip.install(wrapper, createCardTooltip(card, onField));

        if (attacker || target) {
            Label badge = new Label(attacker ? "ATACANTE" : "ALVO");
            badge.getStyleClass().add("card-state-badge");
            if (target) {
                badge.getStyleClass().add("card-state-badge-target");
            }
            StackPane.setAlignment(badge, Pos.TOP_CENTER);
            StackPane.setMargin(badge, new Insets(-4, 0, 0, 0));
            wrapper.getChildren().add(badge);
        }
        return wrapper;
    }

    /**
     * Creates a card only with its image, without the ATK/DEF values.
     * Used to decorate the menu and the end screen.
     *
     * @param card   card to show
     * @param width  width of the card
     * @param height height of the card
     * @return node of the card
     */
    public static StackPane createArtCard(Card card, double width, double height) {
        Pane art = createCardArt(card, width - 4, height - 4);
        Rectangle clip = new Rectangle(width - 4, height - 4);
        clip.setArcWidth(22);
        clip.setArcHeight(22);
        art.setClip(clip);

        StackPane cardBox = new StackPane(art);
        cardBox.getStyleClass().add("menu-card");
        cardBox.setMinSize(width, height);
        cardBox.setMaxSize(width, height);
        return cardBox;
    }

    // small box with the ATK or DEF value of a card
    private static VBox createStatBox(String title, int value, boolean active) {
        VBox box = new VBox(0);
        box.setAlignment(Pos.CENTER);
        box.setMinWidth(38);
        box.setMaxWidth(42);
        box.setMaxHeight(Region.USE_PREF_SIZE);
        box.getStyleClass().add(active ? "stat-box-active" : "stat-box-inactive");

        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("stat-title");

        Label lblValue = new Label(String.valueOf(value));
        lblValue.getStyleClass().add("stat-value");

        box.getChildren().addAll(lblTitle, lblValue);
        return box;
    }

    /**
     * Creates the art of a card: its image or, if there is no image, a background
     * with the colour of the theme and the name of the card.
     *
     * @param card   card to show
     * @param width  width of the art
     * @param height height of the art
     * @return node with the art
     */
    public static Pane createCardArt(Card card, double width, double height) {
        StackPane pane = new StackPane();
        pane.setMinSize(width, height);
        pane.setMaxSize(width, height);

        Image image = loadCardImage(card);
        if (image != null) {
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(false);
            pane.getChildren().add(imageView);
            return pane;
        }

        if (card.getTheme() == Theme.HEROES) {
            pane.setStyle("-fx-background-color: linear-gradient(to bottom, #34557c, #1c2a3a 65%, #0f0c0a);");
        } else {
            pane.setStyle("-fx-background-color: linear-gradient(to bottom, #7a2419, #2a1410 65%, #0f0c0a);");
        }

        Label lblName = new Label(card.getName().toUpperCase());
        lblName.setWrapText(true);
        lblName.setAlignment(Pos.CENTER);
        lblName.getStyleClass().add("card-art-name");
        StackPane.setAlignment(lblName, Pos.TOP_CENTER);
        StackPane.setMargin(lblName, new Insets(8, 4, 0, 4));
        pane.getChildren().add(lblName);
        return pane;
    }

    // text shown when the mouse is over a card: the special description of the card
    // (each type of card has its own) and its values
    private static Tooltip createCardTooltip(Card card, boolean onField) {
        String text = card.getSpecialDescription()
                + "\nATQ " + card.getAttack() + " - DEF " + card.getDefense();
        if (onField) {
            text += "\nModo: " + modeName(card.getMode());
        }
        Tooltip tooltip = new Tooltip(text);
        tooltip.getStyleClass().add("card-tooltip");
        tooltip.setWrapText(true);
        tooltip.setMaxWidth(260);
        tooltip.setShowDelay(Duration.millis(300));
        return tooltip;
    }

    /**
     * Returns the name of a mode in Portuguese, to show on the screen.
     *
     * @param mode mode of a card
     * @return "Ataque" or "Defesa"
     */
    public static String modeName(Mode mode) {
        if (mode == Mode.ATTACK) {
            return "Ataque";
        }
        return "Defesa";
    }

    /**
     * Returns the name of a difficulty in Portuguese, to show on the screen.
     *
     * @param difficulty difficulty of the match
     * @return "Fácil", "Normal" or "Difícil"
     */
    public static String difficultyName(Difficulty difficulty) {
        if (difficulty == Difficulty.EASY) {
            return "Fácil";
        }
        if (difficulty == Difficulty.NORMAL) {
            return "Normal";
        }
        return "Difícil";
    }
}
