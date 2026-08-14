package boggled.client.views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class WinnerView {

    public static void createAndShowGUI(String firstPlaceName, int firstPlaceScore) {
        JFrame frame = new JFrame("Winner!");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(500, 500);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
        frame.setIconImage(icon.getImage());

        ImageIcon gifIcon = new ImageIcon("src/boggled/client/assets/player_win.gif");
        JLabel gifLabel = new JLabel(gifIcon);
        gifLabel.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);

        JLabel winnerLabel = new JLabel("Winner: " + firstPlaceName);
        winnerLabel.setHorizontalAlignment(JLabel.CENTER);
        JLabel firstScoreLabel = new JLabel("Score: " + firstPlaceScore);
        firstScoreLabel.setHorizontalAlignment(JLabel.CENTER);
        Font font = new Font("Arial", Font.BOLD, 30);

        winnerLabel.setFont(font);
        winnerLabel.setForeground(new Color(255, 215, 0));

        firstScoreLabel.setFont(font);
        firstScoreLabel.setForeground(new Color(128, 0, 128));

        JButton returnButton = new JButton("Return");
        returnButton.setForeground(Color.GREEN);
        returnButton.setBackground(Color.DARK_GRAY);
        returnButton.setMinimumSize(new Dimension(150, 40));
        returnButton.setMaximumSize(new Dimension(150, 40));
        returnButton.setPreferredSize(new Dimension(150, 40));
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
            }
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        contentPanel.revalidate();
        contentPanel.repaint();

        contentPanel.add(winnerLabel, gbc);
        contentPanel.add(firstScoreLabel, gbc);

        gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.SOUTH;
        gbc.insets = new Insets(240, 0, 20, 0);
        contentPanel.add(returnButton, gbc);

        gifLabel.add(contentPanel, BorderLayout.CENTER);

        frame.setContentPane(gifLabel);
        frame.setVisible(true);

        Timer timer = new Timer(100000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
}