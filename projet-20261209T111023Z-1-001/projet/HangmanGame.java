import java.util.ArrayList;
import java.util.HashSet;

/**
 * One round of Hangman: the secret word and the state of the round.
 */
public class HangmanGame {
    public static final int MAX_WRONG = 6;   // 6 mistakes = you lose

    // Possible results of a guess
    public static final int INVALID = 0;          // not a letter
    public static final int ALREADY_GUESSED = 1;
    public static final int CORRECT = 2;
    public static final int WRONG = 3;

    private String secretWord;                              // always UPPERCASE
    private String category;
    private HashSet<Character> guessedLetters = new HashSet<>();  // a Set: no duplicates, fast contains()
    private ArrayList<Character> wrongLetters = new ArrayList<>(); // a List: keeps the order for display
    private int wrongGuesses = 0;

    public HangmanGame(String secretWord, String category) {
        this.secretWord = secretWord.toUpperCase();
        this.category = category;
    }

    /** Try one letter and tell what happened (INVALID, ALREADY_GUESSED, CORRECT or WRONG). */
    public int guess(char letter) {
        letter = Character.toUpperCase(letter);

        if (!Character.isLetter(letter)) {
            return INVALID;
        }
        if (guessedLetters.contains(letter)) {
            return ALREADY_GUESSED;
        }

        guessedLetters.add(letter);
        if (secretWord.indexOf(letter) >= 0) {
            return CORRECT;
        }
        wrongGuesses++;
        wrongLetters.add(letter);
        return WRONG;
    }

    /** The word with "_" for the letters not found yet, e.g. "J _ V _". */
    public String getMaskedWord() {
        StringBuilder sb = new StringBuilder();
        for (char c : secretWord.toCharArray()) {
            if (!Character.isLetter(c) || guessedLetters.contains(c)) {
                sb.append(c);
            } else {
                sb.append('_');
            }
            sb.append(' ');
        }
        return sb.toString().trim();
    }

    public boolean isWon() {
        for (char c : secretWord.toCharArray()) {
            if (Character.isLetter(c) && !guessedLetters.contains(c)) {
                return false;
            }
        }
        return true;
    }

    public boolean isLost() {
        return wrongGuesses >= MAX_WRONG;
    }

    public boolean isOver() {
        return isWon() || isLost();
    }

    /** Points for a won round: fewer mistakes and longer words give more points. */
    public int getScore() {
        if (!isWon()) {
            return 0;
        }
        return (MAX_WRONG - wrongGuesses) * 10 + secretWord.length() * 5;
    }

    /** ASCII drawing of the hangman for the terminal. A body part appears after each mistake. */
    public String getDrawing() {
        char head     = wrongGuesses >= 1 ? 'O'  : ' ';
        char body     = wrongGuesses >= 2 ? '|'  : ' ';
        char leftArm  = wrongGuesses >= 3 ? '/'  : ' ';
        char rightArm = wrongGuesses >= 4 ? '\\' : ' ';
        char leftLeg  = wrongGuesses >= 5 ? '/'  : ' ';
        char rightLeg = wrongGuesses >= 6 ? '\\' : ' ';

        return "  +---+\n"
             + "  |   |\n"
             + "  " + head + "   |\n"
             + " " + leftArm + body + rightArm + "  |\n"
             + " " + leftLeg + " " + rightLeg + "  |\n"
             + "      |\n"
             + "=========";
    }

    // ----- getters -----
    public String getSecretWord() {
        return secretWord;
    }

    public String getCategory() {
        return category;
    }

    public int getWrongGuesses() {
        return wrongGuesses;
    }

    public ArrayList<Character> getWrongLetters() {
        return wrongLetters;
    }

    /** "X, Y, Z" or "-" if there is no mistake yet. */
    public String getWrongLettersText() {
        if (wrongLetters.isEmpty()) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wrongLetters.size(); i++) {
            sb.append(wrongLetters.get(i));
            if (i < wrongLetters.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }
}
