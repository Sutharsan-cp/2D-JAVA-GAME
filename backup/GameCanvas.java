package game;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferStrategy;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameCanvas extends Canvas implements Runnable {
    private boolean running = false;
    private Thread gameThread;

    private Player player;
    private StoryManager storyManager;
    private Image background;
    private List<Platform> obstacles;
    private List<Interactable> interactables;

    private String interactionMessage = "";
    private boolean showMessage = false;
    private List<String> inventory = new ArrayList<>();
    private String currentMap = "forest";

    private int camX = 0, camY = 0;
    private String displayedText = "";
    private int textIndex = 0;
    private long lastCharTime = 0;

    // 🌄 Animation fields
    private List<Image> backgroundFrames = new ArrayList<>();
    private int currentFrameIndex = 0;
    private long lastFrameChangeTime = 0;
    private static final long FRAME_CHANGE_INTERVAL = 100; // in ms

    // --- New: per-map spawn coordinates
    private int spawnX = 100;
    private int spawnY = 100;

    public GameCanvas() {
        JFrame frame = new JFrame("Undertale-like Adventure");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setUndecorated(true); // remove title bar and borders
        frame.add(this);

        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (gd.isFullScreenSupported()) {
            gd.setFullScreenWindow(frame);
        } else {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
        }

        this.setFocusable(true);
        this.requestFocus();

        // Player sprite folder path (expects images inside)
        player = new Player(5, 170, 4, "resources/player1.png");
        storyManager = new StoryManager();

        obstacles = new ArrayList<>();
        obstacles.add(new Platform(300, 200, 100, 50));
        obstacles.add(new Platform(500, 400, 150, 50));

        loadMap("stage0");

        InputHandler input = new InputHandler(player, storyManager, this);
        this.addKeyListener(input);
        this.setFocusable(true);
        this.requestFocus(); // ensure key events
    }

    private void loadMap(String mapName) {
        // Reset both interactables and obstacles each time a map loads
        interactables = new ArrayList<>();
        obstacles = new ArrayList<>();
        currentMap = mapName;

        // Reset default spawn (will be overridden per-map below)
        spawnX = 100;
        spawnY = 100;

        // 🌄 Load background animation frames
        backgroundFrames.clear();
        int frameIndex = 0;
        while (true) {
            try {
                Image frame = ImageIO.read(new File("resources/" + mapName + "_" + frameIndex + ".png"));
                backgroundFrames.add(frame);
                frameIndex++;
            } catch (IOException e) {
                break; // stop loading when no more frames
            }
        }

        // Fallback to single static background
        if (backgroundFrames.isEmpty()) {
            try {
                background = ImageIO.read(new File("resources/" + mapName + ".png"));
            } catch (IOException e) {
                background = null;
                System.out.println("Error loading map: " + e.getMessage());
            }
        } else {
            background = backgroundFrames.get(0);
            currentFrameIndex = 0;
            lastFrameChangeTime = System.currentTimeMillis();
        }

        switch (mapName) {
            case "stage0" -> {
                // set spawn for stage0
                spawnX = 5;
                spawnY = 170;

                // 🌲 Stage0 obstacles (kept as you provided)
                obstacles.add(new Platform(0, 0, 2000, 160));
                obstacles.add(new Platform(0, 300, 1140, 240));
                obstacles.add(new Platform(0, 300, 320, 2000));
                obstacles.add(new Platform(1260, 0, 2000, 2000));
                obstacles.add(new Platform(420, 580, 2000, 140));
                obstacles.add(new Platform(0, 810, 2000, 1000));
                obstacles.add(new Platform(600, 160, 2000, 60));
                obstacles.add(new Platform(1180, 720, 2000, 1000));
                obstacles.add(new Platform(0, 240, 180, 2000));
                obstacles.add(new Platform(0, 280, 450, 200));
                obstacles.add(new Platform(640, 280, 450, 200));
                obstacles.add(new Platform(0, 0, 1000, 160));
                obstacles.add(new Platform(100, 400, 180, 40));

                // 🌼 Stage0 interactables
                interactables.add(new Interactable(1180, 220, 100, 30,
                        "You found the fruit baskets", Interactable.EventType.ITEM, "Fruit baskets"));
                interactables.add(new Interactable(1180, 220, 100, 30,
                        "You found the fruit baskets", Interactable.EventType.MAP_CHANGE, "stage1"));
                interactables.add(new Interactable(40, 140, 20, 30,
                        "Move around with WASD and press E to interact", Interactable.EventType.DIALOGUE, "Tutorial1"));
                interactables.add(new Interactable(300, 140, 20, 30,
                        "Find items to move to next stages", Interactable.EventType.DIALOGUE, "Tutorial2"));
                
            }

            case "stage1" -> {
                // set spawn for stage1
                spawnX = 1180;
                spawnY = 230;

                // 🌲 Stage0 obstacles (kept as you provided)
                obstacles.add(new Platform(0, 0, 2000, 160));
                obstacles.add(new Platform(0, 300, 1140, 240));
                obstacles.add(new Platform(0, 300, 320, 2000));
                obstacles.add(new Platform(1260, 0, 2000, 2000));
                obstacles.add(new Platform(420, 580, 2000, 140));
                obstacles.add(new Platform(0, 810, 2000, 1000));
                obstacles.add(new Platform(600, 160, 2000, 60));
                obstacles.add(new Platform(1180, 720, 2000, 1000));
                obstacles.add(new Platform(0, 240, 180, 2000));
                obstacles.add(new Platform(0, 280, 450, 200));
                obstacles.add(new Platform(640, 280, 450, 200));
                obstacles.add(new Platform(0, 0, 1000, 160));
                obstacles.add(new Platform(100, 400, 180, 40));

                // 🌼 Stage0 interactables
                interactables.add(new Interactable(40, 140, 20, 30,
                        "Move around with WASD and press E to interact", Interactable.EventType.DIALOGUE, "Tutorial1"));
                interactables.add(new Interactable(300, 140, 20, 30,
                        "Find items to move to next stages", Interactable.EventType.DIALOGUE, "Tutorial2"));
                interactables.add(new Interactable(1080, 690, 70, 60,
                        "Find items to move to next stages", Interactable.EventType.MAP_CHANGE, "village"));
                
            }

            case "village" -> {
                // set spawn for village
                spawnX = 400;
                spawnY = 200;

                // 🏘 Village obstacles
                obstacles.add(new Platform(250, 150, 150, 50));
                obstacles.add(new Platform(600, 350, 200, 50));
                obstacles.add(new Platform(250, 150, 150, 50));
                obstacles.add(new Platform(600, 350, 200, 50));
                obstacles.add(new Platform(250, 150, 150, 50));
                obstacles.add(new Platform(600, 350, 200, 50));
                obstacles.add(new Platform(250, 150, 150, 50));
                obstacles.add(new Platform(600, 350, 200, 50));
                obstacles.add(new Platform(250, 150, 150, 50));
                obstacles.add(new Platform(600, 350, 200, 50));

                // 🧓 Village interactables
                interactables.add(new Interactable(100, 100, 50, 50,
                        "An old man greets you: 'Welcome, traveler!'", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(50, 500, 50, 50,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "stage0"));
                interactables.add(new Interactable(700, 200, 50, 50,
                        "You see the castle gates ahead.", Interactable.EventType.MAP_CHANGE, "castle"));
            }

            case "castle" -> {
                // set spawn for castle
                spawnX = 200;
                spawnY = 220;

                // 🏰 Castle obstacles
                obstacles.add(new Platform(400, 250, 200, 50));
                obstacles.add(new Platform(300, 450, 100, 50));

                // 👑 Castle interactables
                interactables.add(new Interactable(500, 300, 50, 50,
                        "The king awaits you in the throne room.", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(50, 500, 50, 50,
                        "You return to the village.", Interactable.EventType.MAP_CHANGE, "village"));
            }
        }

        // Move player to this map's spawn coordinates (single place controlling spawn)
        player.setPosition(spawnX, spawnY);
    }

    public synchronized void start() {
        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public synchronized void stop() {
        running = false;
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        final int FPS = 2;
        final long frameTime = 50 / FPS;

        while (running) {
            long start = System.currentTimeMillis();

            update();
            render();

            long end = System.currentTimeMillis();
            long sleep = frameTime - (end - start);
            if (sleep > 0) {
                try {
                    Thread.sleep(sleep);
                } catch (InterruptedException ignored) {}
            }
        }
    }

    private void update() {
        player.update(obstacles);
        updateCamera();
        updateDialogue();
        updateBackgroundAnimation(); // 🌄 animate background
    }

    private void updateCamera() {
        camX = player.getX() - getWidth() / 2 + 24;
        camY = player.getY() - getHeight() / 2 + 24;
        if (camX < 0) camX = 0;
        if (camY < 0) camY = 0;
    }

    private void updateDialogue() {
        if (showMessage) {
            if (System.currentTimeMillis() - lastCharTime > 30 && textIndex < interactionMessage.length()) {
                displayedText += interactionMessage.charAt(textIndex);
                textIndex++;
                lastCharTime = System.currentTimeMillis();
            }
        } else {
            displayedText = "";
            textIndex = 0;
        }
    }

    private void updateBackgroundAnimation() {
        if (backgroundFrames.isEmpty()) return;
        long now = System.currentTimeMillis();
        if (now - lastFrameChangeTime > FRAME_CHANGE_INTERVAL) {
            currentFrameIndex = (currentFrameIndex + 1) % backgroundFrames.size();
            background = backgroundFrames.get(currentFrameIndex);
            lastFrameChangeTime = now;
        }
    }

    public void tryInteraction() {
        Rectangle playerBounds = player.getBounds();
        for (Interactable obj : interactables) {
            if (obj.canInteract(playerBounds)) {
                handleEvent(obj);
                return;
            }
        }
        showMessage = false;
    }

    private void handleEvent(Interactable obj) {
        showMessage = true;
        interactionMessage = obj.getMessage();
        displayedText = "";
        textIndex = 0;
        lastCharTime = System.currentTimeMillis();

        switch (obj.getType()) {
            case DIALOGUE -> { /* show message only */ }
            case MAP_CHANGE -> {
                // loadMap will set the proper spawn; don't override here
                loadMap(obj.getData());
            }
            case ITEM -> {
                inventory.add(obj.getData());
                obj.deactivate();
            }
        }
    }

    private void render() {
        BufferStrategy bs = getBufferStrategy();
        if (bs == null) {
            createBufferStrategy(3);
            return;
        }

        Graphics2D g = (Graphics2D) bs.getDrawGraphics();

        // Clear background
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        // Draw world/background relative to camera
        if (background != null) {
            g.drawImage(background, -camX, -camY, null);
        }

        // Obstacles
        for (Platform wall : obstacles) {
            wall.render(g, camX, camY);
        }

        // Interactables
        for (Interactable i : interactables) {
            i.render(g, camX, camY);
        }

        // Player
        player.render(g, camX, camY);

        // Dialogue Box
        if (showMessage) {
            g.setColor(new Color(0, 0, 0, 200));
            g.fillRoundRect(50, 420, 700, 140, 20, 20);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Consolas", Font.PLAIN, 18));
            drawWrappedString(g, displayedText, 70, 460, 660, 22);
        } else {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRoundRect(50, 420, 700, 60, 12, 12);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Consolas", Font.PLAIN, 16));
            drawWrappedString(g, storyManager.getCurrentLine(), 70, 440, 660, 20);
        }

        // Inventory
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Inventory: " + inventory, 10, 20);

        g.dispose();
        bs.show();
    }

    private void drawWrappedString(Graphics2D g, String text, int x, int y, int maxWidth, int lineHeight) {
        if (text == null) return;
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        String line = "";
        int curY = y;
        for (String word : words) {
            String test = line.isEmpty() ? word : line + " " + word;
            if (fm.stringWidth(test) > maxWidth) {
                g.drawString(line, x, curY);
                line = word;
                curY += lineHeight;
            } else {
                line = test;
            }
        }
        if (!line.isEmpty()) g.drawString(line, x, curY);
    }
}
