package boggled.client.views;

import boggled.client.Client;
import javax.swing.*;
import java.awt.*;

public class PlayerRegisterView extends JFrame {
    public PlayerRegisterView() {
        SwingUtilities.invokeLater(this::display);
    }

    // Label
    private JLabel usernameLabel = new JLabel("Username");
    private JLabel passwordLabel = new JLabel("Password");
    private JLabel confirmPasswordLabel = new JLabel("Confirm Password");

    // Fields
    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private JPasswordField confirmPasswordField = new JPasswordField();

    // Buttons
    private JButton registerButton = new JButton("Register");
    // Change to JLabel for back button
    private JLabel loginLabel = new JLabel("<html>Already have an account? <u>Log In!</u></html>");

    // Icon and Images
    private ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
    private ImageIcon image = new ImageIcon("src/boggled/client/assets/boggled_register.png");
    private Image image_original = image.getImage();
    private Image image_resized = image_original.getScaledInstance(350, 100, Image.SCALE_SMOOTH);
    private ImageIcon resizedImage = new ImageIcon(image_resized);
    // Success Icon
    protected ImageIcon successIcon = new ImageIcon("src/boggled/client/assets/success-icon.png");
    Image successIcon_original = successIcon.getImage();
    Image successIcon_resized = successIcon_original.getScaledInstance(35, 35, Image.SCALE_SMOOTH);
    ImageIcon resizedSuccessCustomIcon = new ImageIcon(successIcon_resized);

    JLabel imageLabel = new JLabel(resizedImage);

    public void display() {
        /* Events */
        registerButton.addActionListener(register -> {
            register();
        });

        loginLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                new PlayerLoginView();
                dispose();
            }
        });

        /* GRAPHICAL INTERFACE CONFIGURATIONS */
        /* Frame Configuration */
        setTitle("Boggled | Player Registration");
        setVisible(true);
        setSize(420,440);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(icon.getImage());
        setResizable(false);
        setLocationRelativeTo(null);

        /* Panel Configurations */
        JPanel contentPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                ImageIcon bgImage = new ImageIcon("src/boggled/client/assets/space-bg.gif");
                super.paintComponent(g);
                g.drawImage(bgImage.getImage(), 0, 0, getWidth(), getHeight(), this);
            }
        };
        contentPane.setLayout(null);
        setContentPane(contentPane);

        /* Label */
        contentPane.add(usernameLabel);
        usernameLabel.setBounds(70, 180, 120, 25);
        usernameLabel.setForeground(Color.WHITE);

        contentPane.add(passwordLabel);
        passwordLabel.setBounds(70, 220, 120, 25);
        passwordLabel.setForeground(Color.WHITE);

        contentPane.add(confirmPasswordLabel);
        confirmPasswordLabel.setBounds(70, 260, 150, 25);
        confirmPasswordLabel.setForeground(Color.WHITE);

		  contentPane.add(loginLabel);
		  loginLabel.setBounds(105, 335, 200, 30);
		  loginLabel.setForeground(Color.decode("#00ffff"));

		  /* Fields */
        contentPane.add(usernameField);
        usernameField.setBounds(190, 180, 150, 25);

        contentPane.add(passwordField);
        passwordField.setBounds(190, 220, 150, 25);

        contentPane.add(confirmPasswordField);
        confirmPasswordField.setBounds(190, 260, 150, 25);

        /* Buttons */
        contentPane.add(registerButton);
        registerButton.setBounds(140, 300, 120, 30);

        /* Image Label */
        contentPane.add(imageLabel);
        imageLabel.setBounds(-250, -40, 900, 300);
    }

    private void register() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // Validate username
        if (username == null || username.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username cannot be empty.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } else if (!username.matches("[a-zA-Z0-9]+")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username must contain only alphanumeric characters.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } else if (username.length() > 30) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username is too long.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } else if (username.trim().length() <5) {
        JOptionPane.showMessageDialog(
                this, "Username must be at least 5 characters",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
        return;
    }

        // Validate password
        if (password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password cannot be empty.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } else if (password.length() < 6) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password must have at least 6 characters.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } else if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } else if (password.length() > 30) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password is too long.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (Client.register(username, password)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Successfully created an account.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE,
                    resizedSuccessCustomIcon);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Username already taken.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

		  // Clear the text fields
		  usernameField.setText("");
		  passwordField.setText("");
		  confirmPasswordField.setText("");

		  dispose();
		  new PlayerLoginView();
	 } // end of register method
} // end of PlayerRegisterView class
