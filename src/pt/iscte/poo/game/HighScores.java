
package pt.iscte.poo.game;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HighScores {

    private static final String FILE_NAME = "highscores.txt";
    private static final int MAX_SCORES = 10;

    private List<Scores> scores;

    public HighScores() {
        scores = new ArrayList<>();
        loadScores();
    }

    private void loadScores() {
        Path path = Paths.get(FILE_NAME);

        if (!Files.exists(path)) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);

            for (String line : lines) {
                String[] parts = line.split("\\|", -1);

                if (parts.length != 3) {
                    continue;
                }

                String name = parts[0];
                long time = Long.parseLong(parts[1]);
                int moves = Integer.parseInt(parts[2]);

                scores.add(new Scores(name, time, moves));
            }

            sortScores();

        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading highscores: " + e.getMessage());
        }
    }

    public void addScore(String playerName, long time, int moves) {
        String safeName = playerName.replace("|", "-")
                                    .replace("\n", " ")
                                    .replace("\r", " ");

        scores.add(new Scores(safeName, time, moves));

        sortScores();

        if (scores.size() > MAX_SCORES) {
            scores = new ArrayList<>(scores.subList(0, MAX_SCORES));
        }

        saveScores();
    }

    private void sortScores() {
        scores.sort(
            Comparator.comparingLong(Scores::getTime)
                      .thenComparingInt(Scores::getMoves)
        );
    }

    private void saveScores() {
        Path path = Paths.get(FILE_NAME);

        try (BufferedWriter writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8)) {

            for (Scores score : scores) {
                writer.write(
                    score.getPlayerName() + "|" +
                    score.getTime() + "|" +
                    score.getMoves()
                );
                writer.newLine();
            }

        } catch (IOException e) {
            System.err.println("Error saving highscores: " + e.getMessage());
        }
    }

    public List<Scores> getScores() {
        return new ArrayList<>(scores);
    }
}
