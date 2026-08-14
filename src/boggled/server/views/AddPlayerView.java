package boggled.server.views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import boggled.server.Server;
import boggled.server.ServerImplementation;
import boggled.server.models.tables.player.Player;

public class AddPlayerView extends JFrame implements Server.ServerShutdownListener {
	 private static AddPlayerView instance;

	 public AddPlayerView() {
		  Server.addServerShutdownListener(this);
		  SwingUtilities.invokeLater(this::display);
		  addWindowListener(new WindowAdapter() {
				@Override
				public void windowClosed(WindowEvent e) {
					 instance = null;
				}
		  });
	 }

	 public static AddPlayerView getInstance() {
		  if (instance == null) {
				instance = new AddPlayerView();
		  } else {
				JOptionPane.showMessageDialog(null,
														"An Add Player window is already open.",
														"Error", JOptionPane.ERROR_MESSAGE);
		  }
		  return instance;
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
	 private JButton addPlayerButton = new JButton("Add Player");

	 // Icon and Images
	 private ImageIcon icon = new ImageIcon("src/boggled/server/assets/boggled_icon.png");
	 private ImageIcon image = new ImageIcon("src/boggled/server/assets/boggled_add-player.png");
	 private Image image_original = image.getImage();
	 private Image image_resized = image_original.getScaledInstance(350, 100, Image.SCALE_SMOOTH);
	 private ImageIcon resizedImage = new ImageIcon(image_resized);

	 // Success Icon
	 protected ImageIcon successIcon = new ImageIcon("src/boggled/client/assets/success-icon.png");
	 Image successIcon_original = successIcon.getImage();
	 Image successIcon_resized = successIcon_original.getScaledInstance(35, 35, Image.SCALE_SMOOTH);
	 ImageIcon resizedSuccessCustomIcon = new ImageIcon(successIcon_resized);

	 public void display ( ) {
		  /* Events */
		  addPlayerButton.addActionListener(addPlayer -> {
				try {
					 addPlayer();
				} catch (Exception e) {
					 throw new RuntimeException(e);
				}
		  });

		  /* GRAPHICAL INTERFACE CONFIGURATIONS */
		  /* Frame Configuration */
		  setTitle("Boggled | Add Player");
		  setVisible(true);
		  setSize(420, 440);
		  setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		  setIconImage(icon.getImage());
		  setResizable(false);
		  setLocationRelativeTo(null);

		  /* Panel Configurations */
		  JPanel contentPane = new JPanel() {
				@Override
				protected void paintComponent (Graphics g) {
					 ImageIcon bgImage = new ImageIcon("src/boggled/server/assets/space-bg.gif");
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

		  /* Fields */
		  contentPane.add(usernameField);
		  usernameField.setBounds(190, 180, 150, 25);

		  contentPane.add(passwordField);
		  passwordField.setBounds(190, 220, 150, 25);

		  contentPane.add(confirmPasswordField);
		  confirmPasswordField.setBounds(190, 260, 150, 25);

		  /* Buttons */
		  contentPane.add(addPlayerButton);
		  addPlayerButton.setBounds(140, 300, 120, 30);

		  /* Image Label */
		  JLabel imageLabel = new JLabel(resizedImage);
		  contentPane.add(imageLabel);
		  imageLabel.setBounds(- 250, - 40, 900, 300);
	 } // end of display method

	 private void addPlayer() throws Exception {
		  String username = usernameField.getText();
		  String password = new String(passwordField.getPassword());
		  String confirmPassword = new String(confirmPasswordField.getPassword());

		  // Validate username and password
		  if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
				JOptionPane.showMessageDialog(
						  this,
						  "Please fill in all fields.",
						  "Error",
						  JOptionPane.ERROR_MESSAGE);
				return;
		  }

		  if (!password.equals(confirmPassword)) {
				JOptionPane.showMessageDialog(
						  this,
						  "Passwords do not match.",
						  "Error",
						  JOptionPane.ERROR_MESSAGE);
				return;
		  }

		  if (ServerImplementation.getInstance().isPlayerExists(username)) {
				JOptionPane.showMessageDialog(
						  this,
						  "Username already taken.",
						  "Registration Failed",
						  JOptionPane.ERROR_MESSAGE);
				return;
		  }

		  SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
				@Override
				protected Void doInBackground() {
					 Player player = new Player(0, username, password, "offline", false, 0);
					 ServerImplementation.getInstance().addPlayer(username, password);
					 return null;
				}

				@Override
				protected void done() {
					 if (isCancelled()) {
						  return;
					 }

					 try {
						  get(); // Check for exceptions
					 } catch (Exception e) {
						  JOptionPane.showMessageDialog(
									 AddPlayerView.this,
									 "Failed to add player.",
									 "Registration Failed",
									 JOptionPane.ERROR_MESSAGE);
						  return;
					 }

					 JOptionPane.showMessageDialog(
								AddPlayerView.this,
								"Successfully added a player.",
								"Add Player Successful",
								JOptionPane.INFORMATION_MESSAGE,
								resizedSuccessCustomIcon);

					 // Clear the text fields
					 usernameField.setText("");
					 passwordField.setText("");
					 confirmPasswordField.setText("");

					 dispose();
					 ServerManageView.updatePlayerTable(); // Update the player table
				}
		  };
		  worker.execute();
	 } // end of addPlayer method

	 @Override
	 public void onServerShutdown() {
		  JOptionPane.showMessageDialog(this,
												  "Server has been shutdown. Cannot add player.",
												  "Error", JOptionPane.ERROR_MESSAGE);
		  dispose();
	 }
} // end of AddPlayerView class