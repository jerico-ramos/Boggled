package boggled.server.views;

import boggled.server.Server;
import boggled.server.models.tables.BoggledDB;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.OutputStream;
import java.io.PrintStream;

public class ServerMainView extends JFrame {

    public ServerMainView() {
        SwingUtilities.invokeLater(this::display);

        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                Server.shutdownServer();
            }
        });
    }

    // Icon
    protected ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
    protected ImageIcon dashboardLogo = new ImageIcon("src/boggled/client/assets/boggled_icon.png");

    // Color
    protected Color primaryColor = Color.decode("#7b44e4");
    protected Color secondaryColor = Color.decode("#212121");

    // Border
    protected Border primaryBorder = BorderFactory.createLineBorder(primaryColor);
    protected Border secondaryBorder = BorderFactory.createLineBorder(secondaryColor);

    // Buttons
    protected JButton startServerButton = new JButton("Start Server");
    protected JButton stopServerButton = new JButton("Close Server");
    protected JButton manageUsersButton = new JButton("Manage");
    protected JButton clearButton = new JButton("Clear");

    // Panels
    protected JPanel sidePanel = new JPanel();
    protected JPanel mainPanel = new JPanel();

    // Log
    protected JTextArea logText = new JTextArea(20, 20);
    protected JScrollPane scrollPane = new JScrollPane(logText);
    protected JLabel logLabel = new JLabel("Server Audit Log");
    private boolean isServerRunning = false;

    public void display() {
        /* Events */
        startServerButton.addActionListener(startServer -> {
            try {
                Server.startServer();
                BoggledDB.setConnection();
                isServerRunning = true;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        stopServerButton.addActionListener(stopServer -> {
            clearLogText();
            isServerRunning = false;
            Server.shutdownServer();
            BoggledDB.logoutAllPlayers();
            BoggledDB.closeConnection();
        });

        manageUsersButton.addActionListener(e -> {
            if (isServerRunning) {
                ServerManageView manageView = ServerManageView.getInstance();
                manageView.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                                              "Server is not running. Please start the server first.",
                                              "Error",
                                              JOptionPane.ERROR_MESSAGE);
            }
        });

        clearButton.addActionListener(clearText -> {
            clearLogText();
        });


        // Redirect output streams
        redirectSystemStreams();

        // Dashboard Logo
        Image dashboard_original = dashboardLogo.getImage();
        Image dashboard_resized = dashboard_original.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        ImageIcon resizedDashboardLogo = new ImageIcon(dashboard_resized);
        JLabel dashboardLabel = new JLabel(resizedDashboardLogo);


        /* GRAPHICAL INTERFACE CONFIGURATIONS */
        /* Frame Configuration */
        setTitle("Server | Admin Dashboard");
        setSize(750, 500);
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        setIconImage(icon.getImage());

        /* Panel Configurations */
        add(sidePanel);
        sidePanel.setLayout(null);
        sidePanel.setBorder(primaryBorder);
        sidePanel.setBackground(Color.decode("#212121"));
        sidePanel.setBounds(0, 0, 200, 461);

        // Logo
        sidePanel.add(dashboardLabel);
        dashboardLabel.setBounds(20, -40, 170, 200);

        // Buttons
        sidePanel.add(startServerButton);
        startServerButton.setBounds(30, 360, 150, 25);
        startServerButton.setBackground(Color.decode("#30DE21"));

        sidePanel.add(stopServerButton);
        stopServerButton.setBounds(30, 390, 150, 25);
        stopServerButton.setBackground(Color.decode("#FF2147"));

        sidePanel.add(manageUsersButton);
        manageUsersButton.setBounds(30, 130, 150, 25);
        manageUsersButton.setBackground(Color.decode("#D9D9D9"));

        add(mainPanel);
        mainPanel.setLayout(null);
        mainPanel.setBorder(primaryBorder);
        mainPanel.setBackground(Color.decode("#212121"));
        mainPanel.setBounds(200, 0, 550, 500);

        // Logs
        logLabel.setForeground(Color.WHITE);
        logLabel.setBounds(210, 10, 100, 20);

        logText.setBackground(Color.decode("#2b2d30"));
        logText.setEditable(false);
        logText.setLineWrap(true);
        logText.setWrapStyleWord(true);
        logText.setForeground(Color.WHITE);
        logText.setFont(new Font("Arial", Font.PLAIN, 12));

        scrollPane.setBounds(210, 30, 515, 300);
        scrollPane.setBorder(secondaryBorder);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        mainPanel.add(scrollPane);
        mainPanel.add(logLabel);

        // Clear Button
        mainPanel.add(clearButton);
        clearButton.setBounds(625, 340, 100, 25);
        clearButton.setBackground(Color.decode("#D9D9D9"));
    }

    private void redirectSystemStreams() {
        OutputStream out = new OutputStream() {
            @Override
            public void write(int b) {
                updateTextArea(String.valueOf((char) b));
            }

            @Override
            public void write(byte[] b, int off, int len) {
                updateTextArea(new String(b, off, len));
            }

            @Override
            public void write(byte[] b) {
                write(b, 0, b.length);
            }
        };

        // Redirect standard output to the custom OutputStream
        System.setOut(new PrintStream(out, true));
        System.setErr(new PrintStream(out, true));
    }

    // Method to update the JTextArea with log messages
    private void updateTextArea(final String text) {
        SwingUtilities.invokeLater(() -> {
            logText.append(text);
            logText.setCaretPosition(logText.getDocument().getLength());
        });
    }

    public void clearLogText() {
        logText.setText("");
    }
}

