package org.hero;
import java.awt.*;
import java.awt.event.KeyEvent;

public class MainMenuScreen {

    private boolean visible = true;  // shown by default at launch

    public boolean isVisible() { return visible; }

    public void keyPressed(int keyCode, Runnable onStart) {
        if (!visible) return;
        if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
            visible = false;
            onStart.run();
        }
    }

    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (!visible) return;

        // Background
        g2d.setColor(Color.decode("#1a1a2e"));
        g2d.fillRect(0, 0, screenWidth, screenHeight);

        // Decorative platform strips for visual flavour
        g2d.setColor(Color.decode("#16213e"));
        g2d.fillRoundRect(60,  screenHeight - 160, 220, 18, 8, 8);
        g2d.fillRoundRect(340, screenHeight - 260, 180, 18, 8, 8);
        g2d.fillRoundRect(580, screenHeight - 200, 260, 18, 8, 8);
        g2d.fillRoundRect(860, screenHeight - 300, 140, 18, 8, 8);
        g2d.setColor(Color.decode("#e94560"));
        g2d.fillRoundRect(60,  screenHeight - 160, 220, 6, 4, 4);
        g2d.fillRoundRect(340, screenHeight - 260, 180, 6, 4, 4);
        g2d.fillRoundRect(580, screenHeight - 200, 260, 6, 4, 4);
        g2d.fillRoundRect(860, screenHeight - 300, 140, 6, 4, 4);

        // Title
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 72));
        String title = "PLATFORMER";
        FontMetrics fm = g2d.getFontMetrics();
        int titleX = (screenWidth - fm.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, screenHeight / 2 - 60);

        // Accent line under title
        int lineW = fm.stringWidth(title);
        g2d.setColor(Color.decode("#e94560"));
        g2d.setStroke(new BasicStroke(4));
        g2d.drawLine((screenWidth - lineW) / 2, screenHeight / 2 - 44,
                (screenWidth + lineW) / 2, screenHeight / 2 - 44);

        // Subtitle
        g2d.setColor(new Color(200, 200, 200));
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 18));
        String sub = "Avoid the enemies. Reach the end.";
        fm = g2d.getFontMetrics();
        g2d.drawString(sub, (screenWidth - fm.stringWidth(sub)) / 2, screenHeight / 2 + 10);

        // Pulsing prompt — blinks using system time
        boolean blink = (System.currentTimeMillis() / 600) % 2 == 0;
        if (blink) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Monospaced", Font.PLAIN, 24));
            String prompt = "Press ENTER to start";
            fm = g2d.getFontMetrics();
            g2d.drawString(prompt, (screenWidth - fm.stringWidth(prompt)) / 2, screenHeight / 2 + 80);
        }

        // Controls hint at bottom
        g2d.setColor(new Color(120, 120, 140));
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 14));
        String controls = "WASD / Arrow Keys to move   |   SPACE to jump";
        fm = g2d.getFontMetrics();
        g2d.drawString(controls, (screenWidth - fm.stringWidth(controls)) / 2, screenHeight - 30);
    }
}