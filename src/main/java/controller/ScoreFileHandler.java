package controller;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Reads and writes the scores of the games in a text file (CSV),
 * so the maximum score is kept after the application is closed.
 * Each line of the file has the name of the winner and the final score,
 * for example: {@code Fernando,135}
 */
public class ScoreFileHandler {

    private String fileName;

    /**
     * Creates the handler of the scores file.
     *
     * @param fileName name (or path) of the file with the scores
     */
    public ScoreFileHandler(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Reads all the scores of the file and adds them to the controller.
     * Lines with a wrong format are ignored.
     *
     * @param controller controller that keeps the history of scores
     * @throws IOException if the file does not exist or cannot be read
     */
    public void loadScores(GameController controller) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    String name = parts[0].trim();
                    int score = Integer.parseInt(parts[1].trim());
                    controller.addScore(name, score);
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    // line with a wrong format, it is ignored
                }
            }
        }
    }

    /**
     * Adds the score of a game to the end of the file.
     * If the file does not exist, it is created.
     *
     * @param name  name of the winner
     * @param score final score of the winner
     * @throws IOException if the file cannot be written
     */
    public void saveScore(String name, int score) throws IOException {
        // the comma separates the values, so it cannot be part of the name
        String cleanName = name.replace(",", " ");
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName, true))) {
            writer.println(cleanName + "," + score);
        }
    }

    /**
     * Returns the name of the file with the scores.
     *
     * @return name of the file with the scores
     */
    public String getFileName() {
        return fileName;
    }
}
