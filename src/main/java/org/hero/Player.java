package org.hero;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Player {

    // Position and size
    public float x, y;
    public int width  = 48;
    public int height = 48;

    // Physics
    private float velocityX = 0;
    private float velocityY = 0;

    private static final float SPEED        = 4.0f;
    private static final float JUMP_FORCE   = -14.0f;
    private static final float GRAVITY      = 0.5f;
    private static final float MAX_FALL     = 16.0f;    // terminal velocity

    // State
    public boolean onGround = false;

    // Expose velocity for collision checks
    public float getVelocityY() { return velocityY; }

    // Input — track which keys are currently held
    private boolean leftHeld, rightHeld, jumpHeld;
    private boolean jumpConsumed = false;   // prevents holding jump to re-jump

    // Sprite
    private BufferedImage sprite;

    public Player(float startX, float startY) {
        this.x = startX;
        this.y = startY;
        loadSprite();
    }

    private void loadSprite() {
        try {
            sprite = ImageIO.read(getClass().getResourceAsStream("/player.png"));
        } catch (Exception e) {
            sprite = null;  // falls back to drawing the rectangle
            System.out.println("Could not load player sprite: " + e.getMessage());
        }
    }

    // --- Called by GamePanel's KeyListeners ---
    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_LEFT  || keyCode == KeyEvent.VK_A) leftHeld  = true;
        if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) rightHeld = true;
        if (keyCode == KeyEvent.VK_SPACE) jumpHeld = true;
    }

    public void keyReleased(int keyCode) {
        if (keyCode == KeyEvent.VK_LEFT  || keyCode == KeyEvent.VK_A) leftHeld  = false;
        if (keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D) rightHeld = false;
        if (keyCode == KeyEvent.VK_SPACE) {
            jumpHeld     = false;
            jumpConsumed = false;
        }
    }

    // --- Called every game tick ---
    public void update() {
        handleInput();
        applyGravity();
        move();
        clampToFloor();     // temporary floor until collision detection is added
    }

    private void handleInput() {
        // Horizontal movement
        if (leftHeld)       velocityX = -SPEED;
        else if (rightHeld) velocityX =  SPEED;
        else                velocityX =  0;     // no sliding — stop immediately

        // Jump
        if (jumpHeld && onGround && !jumpConsumed) {
            velocityY    = JUMP_FORCE;
            onGround     = false;
            jumpConsumed = true;
        }
    }

    private void applyGravity() {
        if (!onGround) {
            velocityY += GRAVITY;
            if (velocityY > MAX_FALL) velocityY = MAX_FALL;
        }
    }

    private void move() {
        x += velocityX;
        y += velocityY;
    }

    // Temporary: treat the bottom of the world as solid ground
    private void clampToFloor() {
        float floor = GamePanel.WORLD_HEIGHT - height;
        if (y >= floor) {
            y         = floor;
            velocityY = 0;
            onGround  = true;
        }
    }

    // Called by Platform when player lands on top of it
    public void landOn(int platformTop) {
        y         = platformTop - height;
        velocityY = 0;
        onGround  = true;
    }

    // --- Draw the player ---
    public void draw(Graphics2D g2d) {
        if (sprite != null) {
            // Draw the image scaled to the player's hitbox size
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            // Fallback: plain rectangle with eyes if image didn't load
            g2d.setColor(Color.CYAN);
            g2d.fillRect((int) x, (int) y, width, height);
            g2d.setColor(Color.BLACK);
            g2d.fillOval((int) x + 8,  (int) y + 10, 6, 6);
            g2d.fillOval((int) x + 18, (int) y + 10, 6, 6);
        }
    }
}