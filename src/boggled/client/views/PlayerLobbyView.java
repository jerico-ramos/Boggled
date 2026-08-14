package boggled.client.views;

import boggled.client.Client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class PlayerLobbyView extends JFrame {
    private JButton returnButton;
    private JLabel countdownLabel;

    private static int waitingTime; // 10 seconds
    private Timer timer;

    public PlayerLobbyView() {
        Client.findGame();
        waitingTime = Client.getWaitingTime();
        setTitle("Boggled | Lobby");
        setSize(540, 540);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        initComponents();
        setVisible(true);

        ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
        setIconImage(icon.getImage());

        if (waitingTime < 0) {
            int res = JOptionPane.showConfirmDialog(this,
                                                    "Would you like to start a new game?",
                                                    "No active games found",
                                                    JOptionPane.YES_NO_OPTION,
                                                    JOptionPane.WARNING_MESSAGE);
            if (res == JOptionPane.YES_OPTION) {
                Client.isGameMaster = true;
                Client.createNewGame();
                waitingTime = Client.getWaitingTime();
                startTimer();
            }
        } else {
            startTimer();
        }
    }

    @Override
    public void dispose() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        super.dispose();
    }

    private void startTimer() {
        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                waitingTime--;
                countdownLabel.setText(String.valueOf(waitingTime));
                if (waitingTime <= 0) {
                    timer.stop();
                    if (Client.isGameMaster) {
                        Client.startGame();
                    }
                    dispose();
                }
            }
        });
        timer.start();
    }

    private void initComponents() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image img = new ImageIcon("src/boggled/client/assets/boggled_lobby.png").getImage();
                g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
            }
        };
        panel.setLayout(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel usernameLabel = new JLabel(Client.getPlayerUsername().toUpperCase());
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        usernameLabel.setForeground(Color.WHITE);

        JLabel titleLabel = new JLabel("Waiting for Other Players");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.BLUE);

        // Return Button
        returnButton = new JButton("Return to Main Menu");
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                returnToMainMenu();
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 20, 20);
        panel.add(returnButton, gbc);

        JLabel timerLabel = new JLabel("Time Remaining:");
        countdownLabel = new JLabel("");
        countdownLabel.setFont(new Font("Arial", Font.BOLD, 18));

        timerLabel.setForeground(Color.WHITE);
        countdownLabel.setForeground(Color.WHITE);

        // Username Label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 20, 0, 20);
        panel.add(usernameLabel, gbc);

        // Title Label
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 20, 20, 20);
        panel.add(titleLabel, gbc);

        // Timer Label
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 20, 10, 10);
        panel.add(timerLabel, gbc);

        // Countdown Label
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 10, 20);
        panel.add(countdownLabel, gbc);

        setContentPane(panel);
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Client.logout();
                dispose();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                if (timer != null) {
                    timer.stop();
                }
            }
        });
    }

    private void returnToMainMenu() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                PlayerMainMenuView mainMenu = new PlayerMainMenuView(Client.getPlayerUsername());
                mainMenu.setVisible(true);
            }
        });
    }
}

