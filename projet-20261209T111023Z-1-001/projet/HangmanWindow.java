import javax.swing.*;
import java.awt.*;


public class HangmanWindow extends JFrame {
    private WordBank bank = new WordBank("words.txt");
    private ScoreBoard board = new ScoreBoard();
    private HangmanGame game;

    private DrawingPanel drawing = new DrawingPanel();
    private JLabel wordLabel = new JLabel("", SwingConstants.CENTER);
    private JLabel infoLabel = new JLabel("", SwingConstants.CENTER);
    private JComboBox<String> categoryBox;
    private JButton[] letterButtons = new JButton[26];

    public HangmanWindow() {
        super("Hangman");
        ImageIcon icon = new ImageIcon("icon.png");
        if (icon.getIconWidth() > 0) {        
            setIconImage(icon.getImage());
        }
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // ----- top bar: category, new game, scores -----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        categoryBox = new JComboBox<>(bank.getCategories().toArray(new String[0]));
        JButton newGameButton = new JButton("New Game");
        JButton scoresButton = new JButton("High Scores");
        newGameButton.addActionListener(e -> newGame());
        scoresButton.addActionListener(e -> showScores());
        top.add(new JLabel("Category:"));
        top.add(categoryBox);
        top.add(newGameButton);
        top.add(scoresButton);
        add(top, BorderLayout.NORTH);

        // ----- center: drawing, word, info -----
        wordLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 32));
        infoLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.add(wordLabel);
        textPanel.add(infoLabel);

        JPanel center = new JPanel(new BorderLayout());
        center.add(drawing, BorderLayout.CENTER);
        center.add(textPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // ----- bottom: 26 letter buttons -----
        JPanel letters = new JPanel(new GridLayout(2, 13, 4, 4));
        letters.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        for (int i = 0; i < 26; i++) {
            char letter = (char) ('A' + i);
            JButton button = new JButton(String.valueOf(letter));
            button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
            button.setMargin(new Insets(6, 2, 6, 2));
            button.addActionListener(e -> guess(letter, button));
            letterButtons[i] = button;
            letters.add(button);
        }
        add(letters, BorderLayout.SOUTH);

        newGame();
        pack();
        setLocationRelativeTo(null);   // center on screen
    }

    /** Starts a new round with a random word of the chosen category. */
    private void newGame() {
        String category = (String) categoryBox.getSelectedItem();
        game = new HangmanGame(bank.randomWord(category), category);
        for (JButton b : letterButtons) {
            b.setEnabled(true);
        }
        refresh();
    }

    private void guess(char letter, JButton button) {
        button.setEnabled(false);
        game.guess(letter);
        refresh();
        if (game.isOver()) {
            endGame();
        }
    }

    /** Updates the word, the info text and the drawing. */
    private void refresh() {
        wordLabel.setText(game.getMaskedWord());
        infoLabel.setText("Wrong letters: " + game.getWrongLettersText()
                + "     Lives left: " + (HangmanGame.MAX_WRONG - game.getWrongGuesses()));
        drawing.repaint();
    }

    private void endGame() {
        for (JButton b : letterButtons) {
            b.setEnabled(false);
        }
        if (game.isWon()) {
            String name = JOptionPane.showInputDialog(this,
                    "You won! Score: " + game.getScore() + " points\nEnter your name:",
                    "Victory", JOptionPane.INFORMATION_MESSAGE);
            if (name != null) {                      // null = the player pressed Cancel
                board.add(name, game.getScore());
            }
            showScores();
        } else {
            wordLabel.setText(spaced(game.getSecretWord()));
            JOptionPane.showMessageDialog(this,
                    "You lost! The word was " + game.getSecretWord(),
                    "Game over", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showScores() {
        JOptionPane.showMessageDialog(this, board.getTopText(5), "Top 5", JOptionPane.PLAIN_MESSAGE);
    }

    private String spaced(String word) {
        return String.join(" ", word.split(""));
    }

    /** Draws the gallows and the hangman with Java 2D. */
    private class DrawingPanel extends JPanel {
        DrawingPanel() {
            setPreferredSize(new Dimension(300, 280));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate((getWidth() - 300) / 2, (getHeight() - 280) / 2);   // center the 300x280 drawing

            // gallows
            g2.setColor(new Color(110, 70, 30));
            g2.drawLine(40, 260, 200, 260);   // ground
            g2.drawLine(80, 260, 80, 30);     // pole
            g2.drawLine(80, 30, 190, 30);     // beam
            g2.drawLine(190, 30, 190, 70);    // rope

            // body parts appear after each mistake
            int wrong = (game == null) ? 0 : game.getWrongGuesses();
            g2.setColor(Color.DARK_GRAY);
            if (wrong >= 1) g2.drawOval(170, 70, 40, 40);          // head
            if (wrong >= 2) g2.drawLine(190, 110, 190, 180);       // body
            if (wrong >= 3) g2.drawLine(190, 125, 160, 155);       // left arm
            if (wrong >= 4) g2.drawLine(190, 125, 220, 155);       // right arm
            if (wrong >= 5) g2.drawLine(190, 180, 165, 225);       // left leg
            if (wrong >= 6) g2.drawLine(190, 180, 215, 225);       // right leg
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HangmanWindow().setVisible(true));
    }
}
