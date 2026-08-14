package boggled.client.views;

import boggled.client.Client;
import boggled.server.models.tables.leaderboard.Leaderboard;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

public class PlayerLeaderboardsView extends JFrame {
    private ArrayList<Leaderboard> leaderboards;

    public PlayerLeaderboardsView() {
        setTitle("Boggled | Leaderboards");
        setSize(960, 540);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
        setIconImage(icon.getImage());

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image img = new ImageIcon("src/boggled/client/assets/boggled_leaderboards.png").getImage();
                g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
            }
        };

        panel.setLayout(null);

        JLabel usernameLabel = new JLabel("Player: " + Client.getPlayerUsername().toUpperCase());
        usernameLabel.setBounds(110, 70, 200, 20);
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(usernameLabel);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(110, 100, 100, 30);
        backButton.setBackground(Color.decode("#B026FF"));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.BOLD, 13));
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                PlayerMainMenuView mainMenu = new PlayerMainMenuView(Client.getPlayerUsername());
                mainMenu.setVisible(true);
                dispose();
            }
        });

        DefaultTableModel model = new DefaultTableModel(new String[]{"Username", "Wins", "Unique Word"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        table.getTableHeader().setEnabled(false);
        table.getTableHeader().setVisible(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setBackground(Color.decode("#B026FF"));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        table.setBackground(new Color(0, 0, 0, 0));
        table.setShowGrid(false);
        table.setGridColor(new Color(0, 0, 0, 0));
        table.setSelectionBackground(new Color(0, 0, 0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFocusable(false);
        table.setRowSelectionAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(new Color(0, 0, 0, 0));
                c.setForeground(Color.WHITE);
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        };
        renderer.setForeground(Color.BLACK);
        table.setDefaultRenderer(Object.class, renderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(110, 150, 730, 280);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane);

        panel.add(backButton);
        add(panel);
        setLocationRelativeTo(null);
        setVisible(true);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Client.logout();
                dispose();
            }
        });

        leaderboards = Client.getLeaderboards();
        if (leaderboards != null) {
            for (Leaderboard l : leaderboards) {
                model.addRow(new Object[]{
                        l.username,
                        l.playerWins,
                        l.longestWord
                });
            }
        }
    }
}