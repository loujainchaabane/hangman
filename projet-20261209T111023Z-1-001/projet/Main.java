import java.util.ArrayList;
import java.util.Scanner;

/**
 * Terminal version of Hangman.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        WordBank bank = new WordBank("words.txt");
        ScoreBoard board = new ScoreBoard();

        System.out.println("=====================");
        System.out.println("      HANGMAN");
        System.out.println("=====================");

        boolean playAgain = true;
        while (playAgain) {
            String category = chooseCategory(scanner, bank);
            if (category == null) break;               // input ended

            HangmanGame game = new HangmanGame(bank.randomWord(category), category);
            boolean quit = playRound(scanner, game);

            if (!quit) {
                if (game.isWon()) {
                    System.out.println("\nYOU WON! The word was " + game.getSecretWord());
                    System.out.println("Score: " + game.getScore() + " points");
                    System.out.print("Enter your name: ");
                    String name = scanner.hasNextLine() ? scanner.nextLine() : "Anonymous";
                    board.add(name, game.getScore());
                } else {
                    System.out.println(game.getDrawing());
                    System.out.println("\nYOU LOST! The word was " + game.getSecretWord());
                }
                System.out.println("\n--- Top 5 ---");
                System.out.println(board.getTopText(5));
            }

            System.out.print("\nPlay again? (y/n): ");
            playAgain = scanner.hasNextLine() && scanner.nextLine().trim().equalsIgnoreCase("y");
        }
        System.out.println("Thanks for playing!");
    }

    /** Shows the categories and returns the one chosen by the player. */
    private static String chooseCategory(Scanner scanner, WordBank bank) {
        ArrayList<String> categories = bank.getCategories();
        System.out.println("\nChoose a category:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + categories.get(i));
        }
        while (true) {
            System.out.print("Your choice: ");
            if (!scanner.hasNextLine()) return null;
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= 1 && choice <= categories.size()) {
                    return categories.get(choice - 1);
                }
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            System.out.println("Please type a number between 1 and " + categories.size() + ".");
        }
    }

    /** Plays one round. Returns true if the player typed "quit". */
    private static boolean playRound(Scanner scanner, HangmanGame game) {
        System.out.println("\nCategory: " + game.getCategory());

        while (!game.isOver()) {
            System.out.println("\n" + game.getDrawing());
            System.out.println("\nWord: " + game.getMaskedWord());
            System.out.println("Wrong letters: " + game.getWrongLettersText()
                    + "   (mistakes: " + game.getWrongGuesses() + "/" + HangmanGame.MAX_WRONG + ")");
            System.out.print("Guess a letter (or 'quit'): ");

            if (!scanner.hasNextLine()) return true;
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("quit")) {
                return true;
            }
            if (input.length() != 1) {
                System.out.println("Type ONE letter.");
                continue;
            }

            int result = game.guess(input.charAt(0));
            if (result == HangmanGame.INVALID) {
                System.out.println("That is not a letter.");
            } else if (result == HangmanGame.ALREADY_GUESSED) {
                System.out.println("You already tried that letter.");
            } else if (result == HangmanGame.CORRECT) {
                System.out.println("Good guess!");
            } else {
                System.out.println("Wrong!");
            }
        }
        return false;
    }
}
