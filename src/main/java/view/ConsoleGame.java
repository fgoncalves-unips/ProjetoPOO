package view;

import controller.GameController;
import model.Card;
import model.Deck;
import model.Difficulty;
import model.InvalidActionException;
import model.Mode;
import model.NotEnoughPointsException;
import model.Player;
import model.Theme;

import java.util.List;
import java.util.Scanner;

/**
 * Simple version of the game in the console, used to test the model and the
 * GameController without the JavaFX interface.
 */
public class ConsoleGame {

    private static Scanner scanner = new Scanner(System.in);

    /**
     * Creates the console game. It is not used, because the game runs in the static main method.
     */
    public ConsoleGame() {
    }

    /**
     * Starts the game in the console.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        System.out.println("=== Final Roll: Battle (console) ===");

        Player player1 = createPlayer(1, null);
        Player player2 = createPlayer(2, player1.getName());
        Difficulty difficulty = chooseDifficulty();

        GameController controller = new GameController(player1, player2, difficulty);

        boolean playAgain = true;
        while (playAgain) {
            playGame(controller);
            System.out.println("Max score: " + controller.getMaxScore()
                    + " (" + controller.getMaxScorePlayerName() + ")");
            playAgain = readInt("Play again? (1 - yes, 0 - no): ", 0, 1) == 1;
        }
        System.out.println("Bye!");
    }

    // plays one game until a player wins
    private static void playGame(GameController controller) {
        controller.startGame();

        while (!controller.isGameOver()) {
            playTurn(controller);
            if (!controller.isGameOver()) {
                try {
                    controller.executeTurn(controller.getCurrentPlayer(), controller.getOpponent());
                    if (controller.isGameOver()) {
                        System.out.println("Nobody can attack anymore, the highest score wins ("
                                + controller.getPlayer1().calculateFinalScore() + " vs "
                                + controller.getPlayer2().calculateFinalScore() + ").");
                    }
                } catch (InvalidActionException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }

        Player winner = controller.getWinner();
        System.out.println();
        System.out.println("*** " + winner.getName() + " wins! ***");
        System.out.println("Final score of " + winner.getName() + ": " + winner.calculateFinalScore());
    }

    // menu of the turn, until the player ends the turn or the game ends
    private static void playTurn(GameController controller) {
        boolean endTurn = false;
        while (!endTurn && !controller.isGameOver()) {
            showBoard(controller);
            System.out.println("1 - Buy a card (" + controller.getDifficulty().getBuyCost() + " pts)");
            System.out.println("2 - Summon a card");
            System.out.println("3 - Change the mode of a card");
            System.out.println("4 - Attack");
            System.out.println("5 - Give up");
            System.out.println("0 - End turn");
            int option = readInt("Option: ", 0, 5);

            try {
                switch (option) {
                    case 1:
                        controller.buyCard();
                        System.out.println("You bought a card.");
                        break;
                    case 2:
                        summonCard(controller);
                        break;
                    case 3:
                        int slot = readInt("Slot (1-" + Player.FIELD_SLOTS + "): ", 1, Player.FIELD_SLOTS) - 1;
                        controller.changeMode(slot);
                        System.out.println("Mode changed.");
                        break;
                    case 4:
                        attack(controller);
                        break;
                    case 5:
                        controller.giveUp(controller.getCurrentPlayer());
                        break;
                    default:
                        endTurn = true;
                }
            } catch (InvalidActionException | NotEnoughPointsException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void summonCard(GameController controller) throws InvalidActionException {
        Player player = controller.getCurrentPlayer();
        if (player.getHand().isEmpty()) {
            throw new InvalidActionException("You have no cards in your hand.");
        }
        int handIndex = readInt("Card of the hand (1-" + player.getHand().size() + "): ",
                1, player.getHand().size()) - 1;
        int slot = readInt("Slot (1-" + Player.FIELD_SLOTS + "): ", 1, Player.FIELD_SLOTS) - 1;
        int mode = readInt("Mode (1 - attack, 2 - defense): ", 1, 2);
        if (mode == 1) {
            controller.summonCard(handIndex, slot, Mode.ATTACK);
        } else {
            controller.summonCard(handIndex, slot, Mode.DEFENSE);
        }
    }

    // chooses the attacker and the target, rolls the dice, offers a reroll and resolves the combat
    private static void attack(GameController controller) throws InvalidActionException {
        if (!controller.canAttack()) {
            throw new InvalidActionException("You cannot attack in this turn.");
        }
        Player current = controller.getCurrentPlayer();
        Player opponent = controller.getOpponent();

        int attackerSlot = readInt("Attacking card, slot (1-" + Player.FIELD_SLOTS + "): ",
                1, Player.FIELD_SLOTS) - 1;
        Card attacker = current.getField()[attackerSlot];

        Card defender = null;
        if (hasCards(opponent)) {
            int defenderSlot = readInt("Target, slot of the opponent (1-" + Player.FIELD_SLOTS + "): ",
                    1, Player.FIELD_SLOTS) - 1;
            defender = opponent.getField()[defenderSlot];
            if (defender == null) {
                throw new InvalidActionException("There is no card in that slot.");
            }
        }

        controller.startCombat(attacker, defender);
        showCombat(controller);

        while (current.getPoints() >= GameController.REROLL_COST
                && readInt("Reroll for " + GameController.REROLL_COST + " pts? (1 - yes, 0 - no): ", 0, 1) == 1) {
            try {
                controller.applyReroll(current);
            } catch (NotEnoughPointsException e) {
                System.out.println("Error: " + e.getMessage());
            }
            showCombat(controller);
        }

        controller.resolveCombat(attacker, defender);
        System.out.println("Combat resolved.");
    }

    private static void showCombat(GameController controller) {
        System.out.print("Attacker: dice " + controller.getAttackerRoll()
                + " -> power " + controller.getAttackerPower());
        if (controller.getCombatDefender() != null) {
            System.out.print(" | Defender: dice " + controller.getDefenderRoll()
                    + " -> power " + controller.getDefenderPower());
        } else {
            System.out.print(" | Direct attack");
        }
        System.out.println();
    }

    private static boolean hasCards(Player player) {
        for (Card card : player.getField()) {
            if (card != null) {
                return true;
            }
        }
        return false;
    }

    private static void showBoard(GameController controller) {
        Player current = controller.getCurrentPlayer();
        Player opponent = controller.getOpponent();
        System.out.println();
        System.out.println("----------------------------------------");
        System.out.println("Opponent: " + opponent);
        showField(opponent);
        System.out.println("Turn " + current.getTurnsPlayed() + " of " + current);
        showField(current);
        System.out.println("Hand:");
        List<Card> hand = current.getHand();
        if (hand.isEmpty()) {
            System.out.println("  (empty)");
        }
        for (int i = 0; i < hand.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + hand.get(i));
        }
        System.out.println("Cards in the deck: " + current.getDeck().size());
        System.out.println("----------------------------------------");
    }

    private static void showField(Player player) {
        Card[] field = player.getField();
        for (int i = 0; i < field.length; i++) {
            if (field[i] == null) {
                System.out.println("  [" + (i + 1) + "] empty");
            } else {
                System.out.println("  [" + (i + 1) + "] " + field[i]);
            }
        }
    }

    // usedName is the name of the other player (null for the first player)
    private static Player createPlayer(int number, String usedName) {
        String name = "";
        boolean valid = false;
        while (!valid) {
            System.out.print("Name of player " + number + ": ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                name = "Player " + number;
            }
            if (usedName != null && name.equalsIgnoreCase(usedName)) {
                System.out.println("That name is already used by the other player, choose another one.");
            } else {
                valid = true;
            }
        }
        int theme = readInt("Deck (1 - Heroes, 2 - Monsters): ", 1, 2);
        if (theme == 1) {
            return new Player(name, Theme.HEROES, Deck.createHeroDeck());
        }
        return new Player(name, Theme.MONSTERS, Deck.createMonsterDeck());
    }

    private static Difficulty chooseDifficulty() {
        int option = readInt("Difficulty (1 - Easy, 2 - Normal, 3 - Hard): ", 1, 3);
        if (option == 1) {
            return Difficulty.EASY;
        }
        if (option == 2) {
            return Difficulty.NORMAL;
        }
        return Difficulty.HARD;
    }

    // reads a number between min and max, asking again if the input is not valid
    private static int readInt(String message, int min, int max) {
        while (true) {
            System.out.print(message);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // not a number, ask again
            }
            System.out.println("Invalid option, try again.");
        }
    }
}
