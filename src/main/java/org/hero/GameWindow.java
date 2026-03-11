package org.hero;
import javax.swing.JFrame;

public class GameWindow {
    public static void main(String[] args) {
        JFrame window = new JFrame("2D Platformer");
        GamePanel gamePanel = new GamePanel();

        window.add(gamePanel);
        window.pack();                          // sizes window to fit GamePanel
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLocationRelativeTo(null);     // centers on screen
        window.setResizable(false);
        window.setVisible(true);

        gamePanel.startGameLoop();
    }
}