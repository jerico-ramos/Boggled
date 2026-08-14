package boggled.client.views;

import boggled.client.Client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class PlayerLoginView extends JFrame {
	public PlayerLoginView() {
		SwingUtilities.invokeLater(this::display);
	}

	// Label
	protected JLabel usernameLabel = new JLabel("Username");
	protected JLabel passwordLabel = new JLabel("Password");
	protected JLabel signUpLabel = new JLabel("<html>Don't have an account? <u>Register!</u></html>");
	// Fields
	protected JTextField usernameField = new JTextField();
	protected JPasswordField passwordField = new JPasswordField();
	// Buttons
	protected JButton loginButton = new JButton("Login");
	// Icon and Images
	ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
	ImageIcon image = new ImageIcon("src/boggled/client/assets/boggled_login.png");
	Image image_original = image.getImage();
	Image image_resized = image_original.getScaledInstance(350, 100, Image.SCALE_SMOOTH);
	ImageIcon resizedImage = new ImageIcon(image_resized);
	JLabel imageLabel = new JLabel(resizedImage);

	public void display() {
		/* Events */
		loginButton.addActionListener(this::login);
		signUpLabel.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent evt) {
				register();
			}
		});

		/* GRAPHICAL INTERFACE CONFIGURATIONS */
		/* Frame Configuration */
		setTitle("Boggled | Player Login");
		setVisible(true);
		setSize(420, 440);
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
		usernameLabel.setBounds(70, 210, 120, 25);
		usernameLabel.setForeground(Color.WHITE);
		contentPane.add(passwordLabel);
		passwordLabel.setBounds(70, 250, 120, 25);
		passwordLabel.setForeground(Color.WHITE);
		signUpLabel.setForeground(Color.decode("#00ffff"));
		contentPane.add(signUpLabel);
		signUpLabel.setBounds(105, 335, 200, 30);

		/* Fields */
		contentPane.add(usernameField);
		usernameField.setBounds(190, 210, 120, 25);
		contentPane.add(passwordField);
		passwordField.setBounds(190, 250, 120, 25);

		/* Buttons */
		contentPane.add(loginButton);
		loginButton.setBounds(140, 300, 120, 30);

		/* Image Label */
		contentPane.add(imageLabel);
		imageLabel.setBounds(-250, -40, 900, 300);
	}

	private void login(ActionEvent actionEvent) {
		 String username = usernameField.getText();
		 String password = new String(passwordField.getPassword());

		 // Validate username
		 if (username == null || username.trim().isEmpty()) {
			  JOptionPane.showMessageDialog(
						 this,
						 "Username cannot be empty.",
						 "Login Failed",
						 JOptionPane.ERROR_MESSAGE);
			  return;
		 } else if (!username.matches("[a-zA-Z0-9]+")) {
			  JOptionPane.showMessageDialog(
						 this,
						 "Username must contain only alphanumeric characters.",
						 "Login Failed",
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
						 "Login Failed",
						 JOptionPane.ERROR_MESSAGE);
			  return;
		 } else if (password.length() < 6) {
			  JOptionPane.showMessageDialog(
						 this,
						 "Password too short.",
						 "Login Failed",
						 JOptionPane.ERROR_MESSAGE);
			  return;
		 }


		int result = Client.login(username, password);
		 // Display result
		 if (result == 0) {
			  dispose();
			  new PlayerLoaderView();
		 } else if (result == 1){
			  JOptionPane.showMessageDialog(
						 this,
						 "Already logged in.",
						 "Login Failed",
						 JOptionPane.ERROR_MESSAGE);
		 } else if (result == 2){
			 JOptionPane.showMessageDialog(
					 this,
					 "Invalid username or password.",
					 "Login Failed",
					 JOptionPane.ERROR_MESSAGE);
		 }  else if (result == 3){
			 JOptionPane.showMessageDialog(
					 this,
					 "Your account is banned.",
					 "Login Failed",
					 JOptionPane.ERROR_MESSAGE);
		 } else {
			 JOptionPane.showMessageDialog(
					 this,
					 "An error has occurred. Please try again later.",
					 "Login Failed",
					 JOptionPane.ERROR_MESSAGE);
		 }

	} // end of login method

	private void register() {
		dispose();
		new PlayerRegisterView();
	}// end of register method
} // end of PlayerLoginView class
