package org.hero;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Enemy {

    public float x, y;
    public int width  = 32;
    public int height = 32;

    private BufferedImage sprite;
    private boolean alive = true;

    public Enemy(float x, float y) {
        this.x = x;
        this.y = y;
        loadSprite();
    }

    private void loadSprite() {
        try {
            sprite = ImageIO.read(getClass().getResourceAsStream("/enemy.png"));
        } catch (Exception e) {
            sprite = null; // falls back to drawn shape
        }
    }

    public boolean isAlive() { return alive; }

    // Returns true if the player is touching this enemy
    public boolean checkCollision(Player player) {
        if (!alive) return false;

        return player.x < x + width  &&
                player.x + player.width > x &&
                player.y < y + height &&
                player.y + player.height > y;
    }

    public void draw(Graphics2D g2d) {
        if (!alive) return;

        if (sprite != null) {
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            // Fallback: red spiky blob
            g2d.setColor(Color.decode("#e94560"));
            g2d.fillOval((int) x, (int) y, width, height);

            // Eyes
            g2d.setColor(Color.WHITE);
            g2d.fillOval((int) x + 6,  (int) y + 8, 7, 7);
            g2d.fillOval((int) x + 18, (int) y + 8, 7, 7);
            g2d.setColor(Color.BLACK);
            g2d.fillOval((int) x + 8,  (int) y + 10, 4, 4);
            g2d.fillOval((int) x + 20, (int) y + 10, 4, 4);
        }
    }
}