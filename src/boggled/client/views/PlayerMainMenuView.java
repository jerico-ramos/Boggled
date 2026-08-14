package boggled.client.views;

import boggled.client.views.roundButton.RoundButton;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import boggled.client.Client;

public class PlayerMainMenuView extends JFrame {
    private JLabel usernameLabel;
    private boolean isClosing = false;

    public PlayerMainMenuView(String playerUsername) {
        SwingUtilities.invokeLater(() -> display(playerUsername));
    }

    public void display(String playerUsername) {
        setTitle("Boggled | Main Menu | " + playerUsername.toUpperCase());
        setSize(960, 540);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        // Icon
        ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
        setIconImage(icon.getImage());

        // Panel
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image img = new ImageIcon("src/boggled/client/assets/boggled_main.gif").getImage();
                g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
            }
        };
        panel.setLayout(null); // Use null layout for absolute positioning

        // Logo
        ImageIcon logoIcon = new ImageIcon("src/boggled/client/assets/boggled_logo.png");
        JLabel logoLabel = new JLabel(logoIcon);
        logoLabel.setBounds(90, 50, logoIcon.getIconWidth(), logoIcon.getIconHeight());
        panel.add(logoLabel);

        // Username label
        usernameLabel = new JLabel(playerUsername.toUpperCase());
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setBounds(20, 20, 200, 30);
        panel.add(usernameLabel);

        // Buttons
        Color playColor = Color.decode("#008000");
        RoundButton playButton = new RoundButton("PLAY", playColor);
        playButton.setPreferredSize(new Dimension(200, 50));
        playButton.setForeground(Color.WHITE);
        playButton.setFont(new Font("Arial", Font.BOLD, 18));
        playButton.setBounds(380, 300, 200, 50);
        playButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                PlayerLobbyView lobbyUI = new PlayerLobbyView();
                lobbyUI.setVisible(true);
                SwingUtilities.getWindowAncestor(panel).dispose();
            }
        });
        panel.add(playButton);

        Color leaderboardsColor = Color.BLUE;
        RoundButton leaderboardsButton = new RoundButton("LEADERBOARDS", leaderboardsColor);
        leaderboardsButton.setPreferredSize(new Dimension(200, 50));
        leaderboardsButton.setForeground(Color.WHITE);
        leaderboardsButton.setFont(new Font("Arial", Font.BOLD, 18));
        leaderboardsButton.setBounds(380, 360, 200, 50);
        leaderboardsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                PlayerLeaderboardsView leaderboardsUI = new PlayerLeaderboardsView();
                leaderboardsUI.setVisible(true);
            }
        });
        panel.add(leaderboardsButton);

        Color logoutColor = Color.RED;
        RoundButton logoutButton = new RoundButton("LOGOUT", logoutColor);
        logoutButton.setPreferredSize(new Dimension(200, 50));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 18));
        logoutButton.setBounds(380, 420, 200, 50);
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Client.logout();
                dispose();
            }
        });
        panel.add(logoutButton);

        add(panel);

        // Window Configuration
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (!isClosing) {
                    isClosing = true;
                    Client.logout();
                    dispose();
                }
            }
        });
    }
}
