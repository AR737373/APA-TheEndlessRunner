
package Game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main {

    private static JFrame frame;
    private static GamePanel gamePanel;
    private static GraphicsDevice device;

    private static boolean fullScreen = true;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            frame = new JFrame("APA - The Endless Run");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            gamePanel = new GamePanel();

            frame.add(gamePanel);

            device = GraphicsEnvironment
                    .getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice();

            frame.addKeyListener(new KeyAdapter() {

                public void keyPressed(KeyEvent e) {

                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        exitFullScreen();
                    }
                }
            });

            enterFullScreen();
        });
    }

    public static void enterFullScreen() {

        device.setFullScreenWindow(null);

        frame.dispose();
        frame.setUndecorated(true);
        frame.setSize(
                Toolkit.getDefaultToolkit().getScreenSize()
        );

        frame.setVisible(true);
        device.setFullScreenWindow(frame);

        fullScreen = true;

        gamePanel.requestFocusInWindow();
    }

    public static void exitFullScreen() {

        if (!fullScreen) return;

        device.setFullScreenWindow(null);

        frame.dispose();
        frame.setUndecorated(false);

        frame.setSize(900, 550);
        frame.setLocationRelativeTo(null);

        frame.setVisible(true);

        fullScreen = false;

        gamePanel.requestFocusInWindow();
    }

    public static void exitGame() {

        System.exit(0);
    }
}
