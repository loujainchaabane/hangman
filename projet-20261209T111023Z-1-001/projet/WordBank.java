import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Random;

/**
 * Stores the words by category and picks a random one.
 * Words are read from the file "words.txt" (format: Category:WORD).
 * If the file is missing, a small built-in list is used.
 */
public class WordBank {
    private HashMap<String, ArrayList<String>> words = new HashMap<>();  // category -> list of words
    private Random random = new Random();

    public WordBank(String fileName) {
        loadFromFile(fileName);
        if (words.isEmpty()) {
            loadDefaults();
        }
    }

    private void loadFromFile(String fileName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;                       // skip empty lines and comments
                }
                String[] parts = line.split(":", 2);
                if (parts.length == 2 && !parts[1].trim().isEmpty()) {
                    addWord(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (IOException e) {
            // file not found: the constructor will use the default words
        }
    }

    private void loadDefaults() {
        for (String w : new String[]{"ARRAYLIST", "HASHMAP", "INHERITANCE", "INTERFACE", "COMPILER"}) {
            addWord("Java", w);
        }
        for (String w : new String[]{"TUNISIA", "FRANCE", "JAPAN", "BRAZIL", "CANADA"}) {
            addWord("Countries", w);
        }
        for (String w : new String[]{"ELEPHANT", "GIRAFFE", "DOLPHIN", "PENGUIN", "KANGAROO"}) {
            addWord("Animals", w);
        }
    }

    private void addWord(String category, String word) {
        // if the category does not exist yet, create its list
        if (!words.containsKey(category)) {
            words.put(category, new ArrayList<>());
        }
        words.get(category).add(word.toUpperCase());
    }

    /** All category names, sorted alphabetically. */
    public ArrayList<String> getCategories() {
        ArrayList<String> categories = new ArrayList<>(words.keySet());
        Collections.sort(categories);
        return categories;
    }

    public String randomWord(String category) {
        ArrayList<String> list = words.get(category);
        return list.get(random.nextInt(list.size()));
    }
}
