package boggled.server.views;

import boggled.server.Server;
import boggled.server.ServerImplementation;
import boggled.server.models.tables.BoggledDB;
import boggled.server.models.tables.game.Game;
import boggled.server.models.tables.player.Player;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

@SuppressWarnings("all")
public class ServerManageView extends JFrame implements Server.ServerShutdownListener {
    protected  static JTable gameTable;
    protected static JTable userTable;
    protected int selectedRow;
    private static List<Player> playerList;
    private static List<Game> gameList;
    private DefaultTableModel userModel;
    private DefaultTableModel gameTableModel;

    protected ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
    protected Color primaryColor = Color.decode("#7b44e4");
    protected Border primaryBorder = BorderFactory.createLineBorder(primaryColor);

    // Player
    private JTextField searchField;
    private JButton searchButton;
    private JButton banPlayerButton;
    private JButton deletePlayerButton;
    private JButton editPlayerButton;
    private JButton addPlayerButton;

    // Game
    private JLabel joinTimeLabel;
    private JTextField joinTimeField;
    private JLabel roundDurationLabel;
    private JTextField roundDurationField;
    private JButton applyButton;
    private JButton endGameButton;

    private static ServerManageView instance;

    public ServerManageView() {
        Server.addServerShutdownListener(this);
        initComponents();
        SwingUtilities.invokeLater(this::display);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                instance = null;
            }
        });
    }

    public static ServerManageView getInstance() {
        if (instance == null) {
            instance = new ServerManageView();
        } else {
            JOptionPane.showMessageDialog(null,
                                          "A window is already open.",
                                          "Error", JOptionPane.ERROR_MESSAGE);
        }
        return instance;
    }

    private void initComponents() {
        JButton returnButton = new JButton("Return to Dashboard");
        JTabbedPane tabbedPane = new JTabbedPane();
        setTitle("Server | Admin Management");
        setIconImage(icon.getImage());
        setVisible(true);
        setSize(new Dimension(785, 460));
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel upperPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        upperPanel.add(returnButton);
        upperPanel.setBorder(primaryBorder);
        upperPanel.setBackground(Color.decode("#212121"));
        returnButton.setPreferredSize(new Dimension(165, 25));

        tabbedPane.addTab("Manage Users", manageUsers());
        tabbedPane.addTab("Game Settings", manageGames());

        add(tabbedPane, BorderLayout.CENTER);
        add(upperPanel, BorderLayout.NORTH);

        /* Table Event */
        userTable.getSelectionModel().addListSelectionListener(playerT -> {
            selectedRow = userTable.getSelectedRow();
            if (selectedRow != -1) {
                editPlayerButton.setEnabled(true);
                banPlayerButton.setEnabled(true);
                deletePlayerButton.setEnabled(true);

                int selPlayerId = (int) userTable.getValueAt(selectedRow, 0);
                banPlayerButton.setText(getPlayerById(selPlayerId).isBanned ? "Unban Player" : "Ban Player");
            } else {
                editPlayerButton.setEnabled(false);
                banPlayerButton.setEnabled(false);
                deletePlayerButton.setEnabled(false);
            }
        });

        returnButton.addActionListener(e -> {
            dispose();
        });
    }

    private void display() {
        updatePlayerTable();
        updateGameTable();
    
        joinTimeField.setText(String.valueOf(ServerImplementation.waitingTime));
        roundDurationField.setText(String.valueOf(ServerImplementation.roundDuration));
    
        banPlayerButton.addActionListener(e -> {
            Player p = getSelectedPlayer();
            if (p.isBanned) {
                BoggledDB.unbanPlayer(p);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Successfully unbanned user.", "Information", JOptionPane.INFORMATION_MESSAGE);
                });
            } else {
                BoggledDB.banPlayer(p);
                ServerImplementation.notifyBannedPlayer(p.playerId);
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Successfully banned user.", "Information", JOptionPane.INFORMATION_MESSAGE);
                });
            }
            updatePlayerTable();
        });
    
        addPlayerButton.addActionListener(e -> {
            updatePlayerTable();
            AddPlayerView.getInstance().setVisible(true);
        });
    
        editPlayerButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow!= -1) {
                Player player = getPlayerById((int) userTable.getValueAt(selectedRow, 0));
                // create a dialog to edit the player's details
                EditPlayerDialog dialog = new EditPlayerDialog(player);
                dialog.setVisible(true);
    
                if (dialog.isUpdated()) {
                    // update the player object in the database
                    BoggledDB.updatePlayer(dialog.getUpdatedPlayer());
                    // update the table model
                    updatePlayerTable();
                }
            }
        });
    
        searchButton.addActionListener(e -> {
            updatePlayerTable();
            filterTable();
        });
    
        deletePlayerButton.addActionListener(e -> {
            Player p = getSelectedPlayer();
            SwingUtilities.invokeLater(() -> {
                int response = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete Player " + p.playerId + ", " + p.username + "?", "Delete Player", JOptionPane.YES_NO_OPTION);
                if (response == JOptionPane.YES_OPTION) {
                    BoggledDB.deletePlayer(p.playerId);
                    updatePlayerTable();
                    JOptionPane.showMessageDialog(this, "Successfully deleted player", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            });
        });
    
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase();
        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            boolean match = false;
            String cellValue = model.getValueAt(i, 1).toString().toLowerCase();
            if (cellValue.contains(searchText)) {
                match = true;
            }

            if (!match) {
                model.removeRow(i);
            }
        }
    }

    private Player getPlayerById(int selPlayerId) {
        for (Player p : playerList) {
            if (p.playerId == selPlayerId) {
                return p;
            }
        }
        return null;
    }
    private class EditPlayerDialog extends JDialog {
        private Player player;
        private JTextField usernameField;
        private JTextField passwordField;
        private JComboBox<String> statusComboBox;
        private boolean updated;

        public EditPlayerDialog(Player player) {
            this.player = player;
            setModal(true);
            setLayout(new BorderLayout());
            setLocationRelativeTo(null);
            setIconImage(icon.getImage());

            JPanel panel = new JPanel();
            panel.add(new JLabel("Username:"));
            usernameField = new JTextField(player.username);
            panel.add(usernameField);
            panel.add(new JLabel("Password:"));
            passwordField = new JTextField(player.password);
            panel.add(passwordField);
            panel.add(new JLabel("Status:"));
            String[] statusOptions = {"online", "offline"};
            statusComboBox = new JComboBox<>(statusOptions);
            statusComboBox.setSelectedItem(player.status);
            panel.add(statusComboBox);

            JButton saveButton = new JButton("Save");
            saveButton.addActionListener(e -> {
                player.username = usernameField.getText();
                player.password = passwordField.getText();
                player.status = statusComboBox.getSelectedItem().toString();
                updated = true;
                dispose();
            });

            add(panel, BorderLayout.CENTER);
            add(saveButton, BorderLayout.SOUTH);
            pack();
        }

        public boolean isUpdated() {
            return updated;
        }

        public Player getUpdatedPlayer() {
            return player;
        }
    }

    private JPanel manageUsers() {
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.add(new JLabel("User Management Panel"), BorderLayout.NORTH);

        JPanel userTablePanel = new JPanel(new BorderLayout());
        userTablePanel.setPreferredSize(new Dimension(480, 500));
        userModel = new DefaultTableModel(0, 6) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(userModel);
        userModel.setColumnIdentifiers(new Object[]{"ID", "Username", "Password", "Status", "Is Banned", "Number of Wins"});
        userTable.setDefaultRenderer(Object.class, new BanStatusRenderer());
        userTable.getColumnModel().getColumn(3).setCellRenderer(new PlayerStatusRenderer());
        userTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane userScrollPane = new JScrollPane(userTable);

        userTablePanel.add(userScrollPane, BorderLayout.CENTER);
        userPanel.add(userTablePanel, BorderLayout.CENTER);

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        // Buttons
        searchButton = new JButton("Search");
        searchField = new JTextField(5);
        banPlayerButton = new JButton("Ban");
        deletePlayerButton = new JButton("Delete");
        editPlayerButton = new JButton("Edit");
        addPlayerButton = new JButton("Add");

        toolBar.add(searchButton);
        toolBar.add(searchField);
        toolBar.addSeparator();
        toolBar.add(banPlayerButton);
        toolBar.addSeparator();
        toolBar.add(addPlayerButton);
        toolBar.add(deletePlayerButton);
        toolBar.add(editPlayerButton);

        userPanel.add(toolBar, BorderLayout.SOUTH);

        return userPanel;
    }

    private JPanel manageGames() {
        JPanel gamePanel = new JPanel(new BorderLayout());
        gamePanel.add(new JLabel("Game Management Panel"), BorderLayout.NORTH);

        JPanel gameTablePanel = new JPanel(new BorderLayout());
        gameTablePanel.setPreferredSize(new Dimension(480, 500));
        gameTableModel = new DefaultTableModel(0, 6) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        gameTable = new JTable(gameTableModel);
        gameTableModel.setColumnIdentifiers(new Object[]{"Game ID", "Start Time", "End Time", "Game Status", "Game Winner"});
        gameTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        gameTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gameTable.getColumnModel().getColumn(3).setCellRenderer(new GameStatusRenderer());
        JScrollPane gameScrollPane = new JScrollPane(gameTable);
        gameTablePanel.add(gameScrollPane, BorderLayout.CENTER);
        gamePanel.add(gameTablePanel, BorderLayout.CENTER);


        JToolBar gameToolBar = new JToolBar();
        gameToolBar.setFloatable(false);

        ServerImplementation servant = new ServerImplementation();

        joinTimeLabel = new JLabel("Waiting Time for Players (seconds):");
        joinTimeField = new JTextField(ServerImplementation.waitingTime);
        roundDurationLabel = new JLabel("Round Duration (seconds):");
        roundDurationField = new JTextField(ServerImplementation.roundDuration);
        applyButton = new JButton("Apply Changes");
        applyButton.addActionListener(e -> {
            servant.waitingTime = Integer.parseInt(joinTimeField.getText());
            servant.roundDuration = Integer.parseInt(roundDurationField.getText());
            JOptionPane.showMessageDialog(gamePanel, "Configuration changes applied successfully.", "Information", JOptionPane.INFORMATION_MESSAGE);
        });
        endGameButton = new JButton("End Game");
        endGameButton.addActionListener(e -> {
            int selectedRow = gameTable.getSelectedRow();
            if (selectedRow != -1) {
                int gameId = (int) gameTable.getValueAt(selectedRow, 0);

                SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        servant.stopGame(gameId);
                        BoggledDB.updateGameStatus(gameId, "CANCELLED");
                        return null;
                    }

                    @Override
                    protected void done() {
                        SwingUtilities.invokeLater(() -> {
                            DefaultTableModel model = (DefaultTableModel) gameTable.getModel();
                            model.setValueAt("CANCELLED", selectedRow, 3);
                        });
                        JOptionPane.showMessageDialog(gamePanel, "Game cancelled.", "Cancelled", JOptionPane.WARNING_MESSAGE);
                    }
                };

                worker.execute();

            } else {
                JOptionPane.showMessageDialog(gamePanel, "Please select a game to end.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        gameToolBar.add(joinTimeLabel);
        gameToolBar.add(joinTimeField);
        gameToolBar.addSeparator();
        gameToolBar.add(roundDurationLabel);
        gameToolBar.add(roundDurationField);
        gameToolBar.addSeparator();
        gameToolBar.add(applyButton);
        gameToolBar.add(endGameButton);

        gamePanel.add(gameToolBar, BorderLayout.SOUTH);

        return gamePanel;
    }

    private static boolean isPlayerBanned(int playerId) {
        try {
            for (Player p : BoggledDB.getPlayers()) {
                if (p.playerId == playerId) {
                    return p.isBanned;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    @Override
    public void onServerShutdown ( ) {
        JOptionPane.showMessageDialog(this,
                                      "Server is not running. Please start the server again.",
                                      "Error",
                                      JOptionPane.ERROR_MESSAGE);
        this.dispose();
    }

    private static class PlayerStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component rendererComponent = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String playerStatus = (String) value;
            if (playerStatus.equals("online")) {
                rendererComponent.setBackground(Color.decode("#99DD99"));
            } else if (playerStatus.equals("offline")) {
                rendererComponent.setBackground(Color.decode("#99aa99"));
            } else {
                rendererComponent.setBackground(Color.WHITE);
            }

            return rendererComponent;
        }
    }

    private static class BanStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component rendererComponent = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            // Check if the player in the current row is banned based on the player ID
            int playerId = (int) table.getValueAt(row, 0);
            boolean isBanned = isPlayerBanned(playerId);

            // If the column is the "Banned" column
            if (column == table.getColumnModel().getColumnIndex("Is Banned")) {
                // Set the background color to red if the player is banned
                if (isBanned) {
                    rendererComponent.setBackground(Color.decode("#FF7F7F"));
                } else {
                    // Reset the background color to default
                    rendererComponent.setBackground(Color.decode("#50C878"));
                }
            } else {
                // Reset the background color to default for all other columns
                rendererComponent.setBackground(Color.decode("#FFFFFF"));
            }

            return rendererComponent;
        }
    }

    private static class GameStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component rendererComponent = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String gameStatus = (String) value;
            // Game Status: ACTIVE
            if (gameStatus.equals("ACTIVE")) {
                rendererComponent.setBackground(Color.decode("#50C878"));
            }
            // Game Status: CANCELLED
            else if (gameStatus.equals("CANCELLED")) {
                rendererComponent.setBackground(Color.decode("#FF7F7F"));
            }
            // Game Status: FINDING
            else if (gameStatus.equals("FINDING")) {
                rendererComponent.setBackground(Color.decode("#FFFAC8"));
            }
            // Game Status: FINISHED
            else if (gameStatus.equals("FINISHED")) {
                rendererComponent.setBackground(Color.decode("#99aa99"));
            }

            else {
                rendererComponent.setBackground(Color.WHITE);
            }

            return rendererComponent;
        }
    }

    private static void loadPlayerDataToTable(DefaultTableModel model) {
        List<Player> players = null;
        try {
            players = BoggledDB.getPlayers();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        model.setRowCount(0);

        if (!players.isEmpty()) {
            playerList = players;
            for (Player p : players) {
                model.addRow(new Object[]{
                        p.playerId,
                        p.username,
                        p.password,
                        p.status,
                        p.isBanned ? "Banned" : "Not Banned",
                        p.playerWins
                });
            }
        } else {
            JOptionPane.showMessageDialog(null,
                                          "The players list is empty or null",
                                          "Empty or null players list",
                                          JOptionPane.WARNING_MESSAGE);
        }
    } // end of

    private Player getSelectedPlayer() {
        return getPlayerById((int) userTable.getValueAt(selectedRow, 0));
    }


    public static void updatePlayerTable() {
        if (userTable != null) {
            DefaultTableModel model = (DefaultTableModel) userTable.getModel();
            loadPlayerDataToTable(model);
        }

    } // end of method

    private static void loadGamesToTable(DefaultTableModel model) {
        List<Game> games = null;
        try {
            games = BoggledDB.getGames();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        model.setRowCount(0);

        if (!games.isEmpty()) {
            gameList = games;
            for (Game g : games) {
                model.addRow(new Object[]{
                        g.gameId,
                        g.startTime,
                        g.endTime,
                        g.gameStatus,
                        g.playerWinner,
                });
            }
        } else {
            System.out.println("No existing games");
        }
    }

    public static void updateGameTable() {
        if (gameTable != null) {
            DefaultTableModel model = (DefaultTableModel) gameTable.getModel();
            loadGamesToTable(model);
        }
    }
}
