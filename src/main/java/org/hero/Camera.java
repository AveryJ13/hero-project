package org.hero;
import java.awt.Graphics2D;

public class Camera {

    public float x, y;  // top-left corner of the viewport in world space

    // How quickly the camera catches up to the player (0.0 = never, 1.0 = instant)
    private static final float LERP_SPEED = 0.1f;

    private int worldWidth;
    private int worldHeight;

    public Camera(int worldWidth, int worldHeight) {
        this.worldWidth  = worldWidth;
        this.worldHeight = worldHeight;
    }

    // Call once per update tick
    public void update(Player player) {
        // Target: keep the player centered on screen
        float targetX = player.x + player.width  / 2f - GamePanel.SCREEN_WIDTH  / 2f;
        float targetY = player.y + player.height / 2f - GamePanel.SCREEN_HEIGHT / 2f;

        // Smooth follow using linear interpolation (lerp)
        x += (targetX - x) * LERP_SPEED;
        y += (targetY - y) * LERP_SPEED;

        // Clamp so camera never shows beyond world boundaries
        x = Math.max(0, Math.min(x, worldWidth  - GamePanel.SCREEN_WIDTH));
        y = Math.max(0, Math.min(y, worldHeight - GamePanel.SCREEN_HEIGHT));
    }

    // Call before drawing world objects — translates everything by camera offset
    public void applyTransform(Graphics2D g2d) {
        g2d.translate(-x, -y);
    }
}