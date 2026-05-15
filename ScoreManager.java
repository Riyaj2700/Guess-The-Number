// =============================================================
// ScoreManager.java — Handles saving & loading high scores
// Uses simple file I/O to store scores in a text file.
// =============================================================

import java.io.*;          // For file reading/writing
import java.util.*;        // For ArrayList and Collections
import java.text.SimpleDateFormat; // For date formatting

public class ScoreManager {

    // File where high scores are saved (same folder as the game)
    private static final String SCORE_FILE = "highscores.txt";

    // --- Inner class to hold one score entry ---
    public static class ScoreEntry {
        public int score;        // Total points
        public int rounds;       // Number of rounds played
        public String difficulty; // Easy / Medium / Hard
        public String date;      // When the game was played

        // Constructor
        public ScoreEntry(int score, int rounds, String difficulty, String date) {
            this.score = score;
            this.rounds = rounds;
            this.difficulty = difficulty;
            this.date = date;
        }
    }

    // ---- Save a new score to the file ----
    public static void saveScore(int score, int rounds, String difficulty) {
        try {
            // Open file in append mode (true = don't overwrite)
            FileWriter fw = new FileWriter(SCORE_FILE, true);
            BufferedWriter bw = new BufferedWriter(fw);

            // Get current date as a string
            String date = new SimpleDateFormat("dd-MM-yyyy").format(new Date());

            // Write score as a single line: score|rounds|difficulty|date
            bw.write(score + "|" + rounds + "|" + difficulty + "|" + date);
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("Could not save score: " + e.getMessage());
        }
    }

    // ---- Load all scores from the file ----
    public static ArrayList<ScoreEntry> loadScores() {
        ArrayList<ScoreEntry> scores = new ArrayList<>();

        try {
            File file = new File(SCORE_FILE);

            // If the file doesn't exist yet, return empty list
            if (!file.exists()) {
                return scores;
            }

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            // Read each line and parse it
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|"); // Split by pipe character
                if (parts.length == 4) {
                    int score = Integer.parseInt(parts[0]);
                    int rounds = Integer.parseInt(parts[1]);
                    String difficulty = parts[2];
                    String date = parts[3];
                    scores.add(new ScoreEntry(score, rounds, difficulty, date));
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Could not load scores: " + e.getMessage());
        }

        // Sort scores from highest to lowest
        scores.sort((a, b) -> b.score - a.score);

        // Keep only top 10 scores
        while (scores.size() > 10) {
            scores.remove(scores.size() - 1);
        }

        return scores;
    }

    // ---- Clear all saved scores ----
    public static void clearScores() {
        try {
            // Overwrite the file with nothing
            new FileWriter(SCORE_FILE, false).close();
        } catch (IOException e) {
            System.out.println("Could not clear scores: " + e.getMessage());
        }
    }
}
