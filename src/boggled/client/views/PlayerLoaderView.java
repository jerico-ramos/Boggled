package boggled.client.views;

import boggled.client.Client;

import javax.swing.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.TimeUnit;

public class PlayerLoaderView extends JFrame {

    private JProgressBar progressBar;

    public PlayerLoaderView() {
        setTitle("Boggled | Loading");
        setSize(960, 540);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);


        ImageIcon icon = new ImageIcon("src/boggled/client/assets/boggled_icon.png");
        setIconImage(icon.getImage());

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image img = new ImageIcon("src/boggled/client/assets/boggled_loader.gif").getImage();
                g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
            }
        };

        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 400));

        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(840, 50));
        progressBar.setStringPainted(true);
        progressBar.setForeground(Color.GREEN);
        progressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionForeground() {
                return Color.BLACK;
            }
        });
        panel.add(progressBar);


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

        startProgress();
    }

    private void startProgress() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i <= 100; i++) {
                    progressBar.setValue(i);
                    TimeUnit.MILLISECONDS.sleep(18);
                }
                return null;
            }

            @Override
            protected void done() {
                dispose();
                PlayerMainMenuView mainMenu = new PlayerMainMenuView(Client.getPlayerUsername());
                mainMenu.display(Client.getPlayerUsername());
            }
        };
        worker.execute();
    }
}
