package org.hero;
import java.awt.*;
import java.awt.event.KeyEvent;

public class GameOverScreen {

    private boolean visible = false;

    // Call this to show the screen
    public void show() { visible = true; }

    public boolean isVisible() { return visible; }

    public void keyPressed(int keyCode, Runnable onRestart) {
        if (!visible) return;
        if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
            visible = false;
            onRestart.run();
        }
    }

    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (!visible) return;

        // Dark translucent overlay
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, screenWidth, screenHeight);

        // "GAME OVER" title
        g2d.setColor(Color.decode("#e94560"));
        g2d.setFont(new Font("Monospaced", Font.BOLD, 64));
        String title = "GAME OVER";
        FontMetrics fm = g2d.getFontMetrics();
        int titleX = (screenWidth - fm.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, screenHeight / 2 - 40);

        // Restart prompt
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 24));
        String prompt = "Press SPACE or ENTER to restart";
        fm = g2d.getFontMetrics();
        int promptX = (screenWidth - fm.stringWidth(prompt)) / 2;
        g2d.drawString(prompt, promptX, screenHeight / 2 + 30);
    }
}
