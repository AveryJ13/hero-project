package org.hero;
import java.awt.*;

public class Platform {

    public int x, y, width, height;
    private Color color;

    public Platform(int x, int y, int width, int height) {
        this.x      = x;
        this.y      = y;
        this.width  = width;
        this.height = height;
        this.color  = Color.decode("#16213e");
    }

    // Returns true if the player is colliding from above and should land
    public boolean checkCollision(Player player) {
        // AABB overlap check
        if (player.x + player.width  <= x ||
                player.x                 >= x + width  ||
                player.y + player.height <= y ||
                player.y                 >= y + height) {
            return false; // no overlap
        }

        // Only resolve if player is falling and their feet are inside the top portion
        float playerFeet   = player.y + player.height;
        float playerPrevFeet = playerFeet - player.getVelocityY();

        if (player.getVelocityY() >= 0 && playerPrevFeet <= y + 8) {
            player.landOn(y);
            return true;
        }

        return false;
    }

    public void draw(Graphics2D g2d) {
        // Platform body
        g2d.setColor(color);
        g2d.fillRoundRect(x, y, width, height, 8, 8);

        // Bright top edge so it reads clearly as something to stand on
        g2d.setColor(Color.decode("#e94560"));
        g2d.fillRoundRect(x, y, width, 6, 4, 4);

        // Subtle inner highlight
        g2d.setColor(new Color(255, 255, 255, 20));
        g2d.fillRoundRect(x + 2, y + 6, width - 4, height / 3, 4, 4);
    }
}
