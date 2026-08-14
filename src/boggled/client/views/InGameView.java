package boggled.client.views;

import boggled.client.Client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class InGameView extends JFrame {

    private final JLabel roundLabel;
    private int roundNumber = 1;
    private JButton[][] letterButtons;
    private final JLabel timerLabel;
    private final JButton submitButton;
    private JLabel usernameLabel;
    private final JLabel feedbackLabel;
    private final JTextField wordInputField;
    private final Timer timer;
    private int timeLeft = 30;
    private Random random;
    private final JPanel gridPanel;
    private HashSet<String> validWords;
    private HashSet<String> wordList;
    private String letters = "";
    private final JPanel submittedWordsPanel;
    private final JLabel submittedWordsLabel;
    private JLabel scoreLabel;

    public InGameView() {
        validWords = readValidWords();
        timeLeft = Client.gameDuration;

        setTitle("Boggled | " + Client.getPlayerUsername().toUpperCase());
        setSize(960, 810);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Client.logout();
                dispose();
            }
        });

        ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
        setIconImage(icon.getImage());

        ImageIcon backgroundImage = new ImageIcon("src/boggled/client/assets/boggled_play.gif");
        JLabel backgroundLabel = new JLabel(backgroundImage);
        backgroundLabel.setBounds(0, 0, 960, 810);
        add(backgroundLabel);

        gridPanel = new JPanel(new GridLayout(4, 5, 10, 10));
        gridPanel.setBackground(Color.decode("#00076f"));
        gridPanel.setBounds(210, 150, 510, 410);
        letterButtons = new JButton[4][5];

        random = new Random();

        wordInputField = new JTextField();
        wordInputField.setBounds(358, 655, 250, 70);
        wordInputField.setFont(new Font("Arial", Font.BOLD, 25));
        wordInputField.setForeground(Color.green);
        wordInputField.setOpaque(false);
        backgroundLabel.add(wordInputField);
        //bottomPanel.add(wordInputField);

        submitButton = new JButton("S U B M I T");
        submitButton.setBounds(640, 675, 167, 33);
        submitButton.setFont(new Font("Arial", Font.BOLD, 18));
        submitButton.setForeground(Color.GREEN);
        submitButton.setContentAreaFilled(false);
        submitButton.setBorderPainted(false);
        submitButton.setFocusPainted(false);
        submitButton.setOpaque(false);
        backgroundLabel.add(submitButton);

        usernameLabel = new JLabel("Player: " + Client.getPlayerUsername().toUpperCase());
        usernameLabel.setBounds(200, 10, 400, 20);
        usernameLabel.setForeground(Color.decode("#FF10F0"));
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 25));
        backgroundLabel.add(usernameLabel);

        roundLabel = new JLabel("Round " + roundNumber);
        roundLabel.setBounds(789, 60, 200, 20);
        roundLabel.setForeground(Color.decode("#FF10F0"));
        roundLabel.setFont(new Font("Arial", Font.BOLD, 20));
        backgroundLabel.add(roundLabel);

        timerLabel = new JLabel("Time Left: " + timeLeft); //Done
        timerLabel.setBounds(789, 83, 200, 20);
        timerLabel.setForeground(Color.decode("#FF10F0"));
        timerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        backgroundLabel.add(timerLabel);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setBounds(789, 106, 200, 20);
        scoreLabel.setForeground(Color.decode("#FF10F0"));
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 20));
        backgroundLabel.add(scoreLabel);

        feedbackLabel = new JLabel("");
        feedbackLabel.setBounds(10, 104, 400, 20);
        feedbackLabel.setForeground(Color.WHITE);
        backgroundLabel.add(feedbackLabel);

        // Panel for submitted words
        submittedWordsPanel = new JPanel();
        submittedWordsPanel.setOpaque(false);
        submittedWordsPanel.setLayout(new BoxLayout(submittedWordsPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(submittedWordsPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBounds(10, 150, 180, 400);
        scrollPane.setBorder(null);
        backgroundLabel.add(scrollPane);

        JLabel titleLabel = new JLabel("Submitted Words");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.decode("#FF10F0"));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        submittedWordsPanel.add(titleLabel);

        submittedWordsLabel = new JLabel("<html></html>"); //Corresponding score of the word
        submittedWordsLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        submittedWordsLabel.setForeground(Color.GREEN);
        submittedWordsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        submittedWordsPanel.add(submittedWordsLabel);

        backgroundLabel.add(gridPanel);
        //backgroundLabel.add(bottomPanel);

        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                timerLabel.setText("Time Left: " + timeLeft);
                if (timeLeft <= 0) {
                    timer.stop();
                    endGame();
                }
            }
        });

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String word = wordInputField.getText().trim().toLowerCase();
                if (!word.isEmpty()) {
                    validateWord(word);
                    wordInputField.setText(""); // Clear the text field after submitting
                }
            }
        });

        wordInputField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String word = wordInputField.getText().trim().toLowerCase();
                if (!word.isEmpty()) {
                    validateWord(word);
                    wordInputField.setText(""); // Clear the text field after submitting
                }
            }
        });
    }


    public void generateGameBoard(String letters) {
        this.letters = letters;
        gridPanel.removeAll();
        wordList = new HashSet<>();

        int index = 0;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                JButton button = new JButton(String.valueOf(letters.charAt(index++)));
                button.setPreferredSize(new Dimension(90, 90));
                button.setFont(new Font("Arial", Font.BOLD, 36));
                button.setBackground(Color.WHITE);
                button.setFocusPainted(false);
                button.setBorderPainted(false);
                letterButtons[i][j] = button;
                gridPanel.add(button);
            }
        }
        startGame();
    }

    private void startGame() {
        timeLeft = Client.gameDuration;
        timer.start();
        submitButton.setEnabled(true);
        clearSubmittedWordsPanel();
    }
    public void clearSubmittedWordsPanel() {
        submittedWordsLabel.setText("<html></html>"); // Clear the contents
    }

    private void endGame() {
        timerLabel.setText("Time's Up!");
        submitButton.setEnabled(false);

        // Calculate the score based on valid words
        if (Client.isGameMaster) {
            Client.calculateScores();
        }
    }

    private int calculateScore() {
        int score = 0;
        String[] words = submittedWordsLabel.getText().replace("<html>", "").replace("</html>", "").split("<br>");
        for (String word : words) {
            if (!word.isEmpty()) {
                String wordOnly = word.split("\\+")[0].trim().replaceAll("\\s", "");
                score += wordOnly.length() - 1;
            }
        }
        return score;
    }

    private HashSet<String> readValidWords() {
        HashSet<String> words = new HashSet<>();
        File file = new File("src/words.txt");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                words.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return words;
    }


    private boolean isValidWord(String word) {
        File file = new File("src/words.txt");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.equalsIgnoreCase(word)) {
                    return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean canFormWord(String word) {
        String lettersCheck = letters;
        for (char letter : word.toCharArray()) {
            int index = lettersCheck.indexOf(letter);
            if (index == -1) {
                return false;
            }

            lettersCheck = lettersCheck.substring(0, index) + lettersCheck.substring(index + 1);
        }
        return true;
    }

    private void validateWord(String word) {
        if (wordList.contains(word)) {
            feedbackLabel.setText("You already submitted the word!");
            feedbackLabel.setBounds(220, 65, 500, 50);
            feedbackLabel.setFont(new Font("Arial", Font.BOLD, 27));
            feedbackLabel.setForeground(Color.RED);
            //startTimer();
            return;
        }
        if (!canFormWord(word)) {
            feedbackLabel.setText("Invalid! Only use provided letters.");
            feedbackLabel.setBounds(220, 65, 500, 50);
            feedbackLabel.setFont(new Font("Arial", Font.BOLD, 27));
            feedbackLabel.setForeground(Color.RED);
            return;
        }
        if (validWords.contains(word)) {
            if (Client.checkWord(word)) {
                feedbackLabel.setText("Valid word!");
                feedbackLabel.setBounds(220, 70, 500, 50);
                feedbackLabel.setFont(new Font("Arial", Font.BOLD, 25));
                feedbackLabel.setForeground(Color.GREEN);
                wordList.add(word);
                updateSubmittedWords(word); // Update the submitted words list
            } else {
                feedbackLabel.setText("Word already submitted by another player!");
                feedbackLabel.setBounds(220, 65, 500, 50);
                feedbackLabel.setFont(new Font("Arial", Font.BOLD, 27));
                feedbackLabel.setForeground(Color.RED);
            }
        } else {
            feedbackLabel.setText("Invalid word!");
            feedbackLabel.setBounds(220, 65, 500, 50);
            feedbackLabel.setFont(new Font("Arial", Font.BOLD, 27));
            feedbackLabel.setForeground(Color.RED);
        }
    }

    private void updateSubmittedWords(String word) {
        String currentText = submittedWordsLabel.getText();
        currentText = currentText.replace("</html>", "") + "<br>" + word + " (+" + word.length() + ")</html>";
        submittedWordsLabel.setText(currentText);
        scoreLabel.setText("Score: " + calculateScore());
    }

    public void showRoundScore(int score, String winner, boolean isGameEnd) {
        SwingUtilities.invokeLater(() -> {

            JOptionPane optionPane = new JOptionPane(winner + " the winner for this round.\nYour score: " + score + ".\n\n" +
                    (isGameEnd ? "Showing game winner after 5 seconds..." : "Loading next round after 5 seconds..."),
                    JOptionPane.PLAIN_MESSAGE);

            JDialog dialog = optionPane.createDialog("Round over!");
            dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
            dialog.setIconImage(icon.getImage());
            Timer timer = new Timer(5000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    dialog.dispose(); // Close the dialog
                    if (isGameEnd) {
                        if (Client.isGameMaster) {
                            Client.isGameMaster = false;
                            Client.getGameRankings();
                        }
                        Client.currentGame = null;
                        Client.gameView = null;
                        dispose();
                        return;
                    }

                    if (Client.isGameMaster) {
                        Client.startGame();
                    }
                }
            });
            timer.setRepeats(false);
            roundNumber++;
            roundLabel.setText("Round " + roundNumber);
            timer.start();
            dialog.setVisible(true);
        });
    }


}
