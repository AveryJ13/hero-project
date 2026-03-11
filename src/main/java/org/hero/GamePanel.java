package org.hero;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel implements Runnable {

    // Window settings
    static final int TILE_SIZE    = 48;
    static final int COLS         = 20;
    static final int ROWS         = 12;
    static final int SCREEN_WIDTH  = TILE_SIZE * COLS;  // 960px
    static final int SCREEN_HEIGHT = TILE_SIZE * ROWS;  // 576px

    // Game loop
    static final int    TARGET_FPS    = 60;
    static final double NS_PER_FRAME  = 1_000_000_000.0 / TARGET_FPS;

    private Thread  gameThread;
    private boolean running = false;

    // World size — bigger than the screen so the camera has room to scroll
    static final int WORLD_WIDTH  = SCREEN_WIDTH  * 3;   // 2880px
    static final int WORLD_HEIGHT = SCREEN_HEIGHT * 2;   // 1152px

    // Game objects
    private Player player;
    private Camera camera;
    private java.util.List<Platform> platforms;
    private java.util.List<Enemy> enemies;
    private GameOverScreen gameOverScreen;
    private MainMenuScreen mainMenuScreen;

    public GamePanel() {
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.decode("#1a1a2e"));
        setFocusable(true);

        // Spawn player near the left side of the world
        player         = new Player(200, WORLD_HEIGHT - 200);
        camera         = new Camera(WORLD_WIDTH, WORLD_HEIGHT);
        platforms      = buildPlatforms();
        enemies        = buildEnemies();
        gameOverScreen = new GameOverScreen();
        mainMenuScreen = new MainMenuScreen();

        // Keyboard input
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (mainMenuScreen.isVisible()) {
                    mainMenuScreen.keyPressed(e.getKeyCode(), () -> {});  // just dismisses the menu
                } else if (gameOverScreen.isVisible()) {
                    gameOverScreen.keyPressed(e.getKeyCode(), () -> resetGame());
                } else {
                    player.keyPressed(e.getKeyCode());
                }
            }
            @Override public void keyReleased(KeyEvent e) {
                if (!mainMenuScreen.isVisible() && !gameOverScreen.isVisible()) {
                    player.keyReleased(e.getKeyCode());
                }
            }
        });
    }

    public void startGameLoop() {
        running    = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    // --- Fixed Timestep Game Loop ---
    @Override
    public void run() {
        double delta    = 0;
        long   lastTime = System.nanoTime();

        while (running) {
            long now = System.nanoTime();
            delta   += (now - lastTime) / NS_PER_FRAME;
            lastTime = now;

            while (delta >= 1) {
                update();
                delta--;
            }

            repaint();

            try { Thread.sleep(1); } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    // --- Update ---
    private void update() {
        if (mainMenuScreen.isVisible()) return;
        if (gameOverScreen.isVisible()) return;

        player.onGround = false;

        for (Platform p : platforms) {
            p.checkCollision(player);
        }

        player.update();

        // Check enemy collisions
        for (Enemy e : enemies) {
            if (e.checkCollision(player)) {
                gameOverScreen.show();
                return;
            }
        }

        camera.update(player);
    }

    // --- Reset everything back to start ---
    private void resetGame() {
        player    = new Player(200, WORLD_HEIGHT - 200);
        enemies   = buildEnemies();
        camera    = new Camera(WORLD_WIDTH, WORLD_HEIGHT);
    }

    // --- Build the level's platforms ---
    private java.util.List<Platform> buildPlatforms() {
        var list = new java.util.ArrayList<Platform>();
        int g    = WORLD_HEIGHT;        // shorthand for ground level
        int T    = TILE_SIZE;

        // Ground floor — spans the whole world
        list.add(new Platform(0, g - T, WORLD_WIDTH, T));

        // --- Section 1: gentle staircase to warm up ---
        list.add(new Platform(300,  g - 150,  160, 20));
        list.add(new Platform(520,  g - 250,  160, 20));
        list.add(new Platform(740,  g - 350,  160, 20));
        list.add(new Platform(960,  g - 450,  160, 20));

        // --- Section 2: wide gap crossing ---
        list.add(new Platform(1200, g - 200,  120, 20));
        list.add(new Platform(1400, g - 300,  100, 20));
        list.add(new Platform(1560, g - 200,  100, 20));
        list.add(new Platform(1720, g - 320,  200, 20));

        // --- Section 3: high platforms with drops ---
        list.add(new Platform(1980, g - 480,  240, 20));
        list.add(new Platform(2100, g - 320,  120, 20));
        list.add(new Platform(2300, g - 500,  180, 20));
        list.add(new Platform(2500, g - 380,  140, 20));

        // --- Section 4: final approach ---
        list.add(new Platform(2650, g - 250,  100, 20));
        list.add(new Platform(2750, g - 400,  260, 20));

        return list;
    }

    // --- Build enemies ---
    // Enemy y positions sit on top of their platform: platformY - enemy.height
    private java.util.List<Enemy> buildEnemies() {
        var list = new java.util.ArrayList<Enemy>();
        int g = WORLD_HEIGHT;

        // One enemy per section — placed on a platform the player must cross
        list.add(new Enemy(580,  g - 250 - 32));   // Section 1: staircase platform
        list.add(new Enemy(1420, g - 300 - 32));   // Section 2: gap crossing
        list.add(new Enemy(2020, g - 480 - 32));   // Section 3: high platform
        list.add(new Enemy(2780, g - 400 - 32));   // Section 4: final approach

        return list;
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        var originalTransform = g2d.getTransform();

        // Apply camera — everything below is in world space
        camera.applyTransform(g2d);

        // Draw platforms
        for (Platform p : platforms) {
            p.draw(g2d);
        }

        // Draw enemies
        for (Enemy e : enemies) {
            e.draw(g2d);
        }

        // Draw player
        player.draw(g2d);

        // Restore transform for HUD
        g2d.setTransform(originalTransform);

        // HUD: player world position
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2d.drawString(String.format("x: %.0f  y: %.0f", player.x, player.y), 12, 20);

        // Game over / main menu drawn in screen space (on top of everything)
        gameOverScreen.draw(g2d, SCREEN_WIDTH, SCREEN_HEIGHT);
        mainMenuScreen.draw(g2d, SCREEN_WIDTH, SCREEN_HEIGHT);

        g2d.dispose();
    }
}