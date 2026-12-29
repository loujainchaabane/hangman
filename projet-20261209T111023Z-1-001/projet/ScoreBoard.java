import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;

/**
 * High scores, saved in the file "scores.txt" (one "name,points" per line).
 */
public class ScoreBoard {
    private static final String FILE_NAME = "scores.txt";
    private ArrayList<Score> scores = new ArrayList<>();

    public ScoreBoard() {
        load();
    }

    public void add(String name, int points) {
        name = name.replace(",", " ").trim();      // a comma would break the file format
        if (name.isEmpty()) {
            name = "Anonymous";
        }
        scores.add(new Score(name, points));
        Collections.sort(scores);                   // best score first (see compareTo below)
        save();
    }

    private void load() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    try {
                        scores.add(new Score(parts[0], Integer.parseInt(parts[1].trim())));
                    } catch (NumberFormatException e) {
                        // ignore a bad line
                    }
                }
            }
        } catch (IOException e) {
            // no file yet: the list stays empty
        }
        Collections.sort(scores);
    }

    private void save() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Score s : scores) {
                out.println(s.name + "," + s.points);
            }
        } catch (IOException e) {
            System.out.println("Could not save the scores: " + e.getMessage());
        }
    }

    /** Text of the best "count" scores. */
    public String getTopText(int count) {
        if (scores.isEmpty()) {
            return "No scores yet. Win a game to be the first!";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < scores.size() && i < count; i++) {
            Score s = scores.get(i);
            sb.append(i + 1).append(". ").append(s.name).append(" - ").append(s.points).append(" pts\n");
        }
        return sb.toString().trim();
    }

    /** One line of the file. Comparable lets Collections.sort() order the scores. */
    private static class Score implements Comparable<Score> {
        String name;
        int points;

        Score(String name, int points) {
            this.name = name;
            this.points = points;
        }

        @Override
        public int compareTo(Score other) {
            return Integer.compare(other.points, this.points);   // higher points first
        }
    }
}
