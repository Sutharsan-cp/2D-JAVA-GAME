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
    //private StoryManager storyManager;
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
        player = new Player(5, 170, 4, "resources/player1");
        //storyManager = new StoryManager();

        obstacles = new ArrayList<>();
        obstacles.add(new Platform(300, 200, 100, 50));
        obstacles.add(new Platform(500, 400, 150, 50));

        loadMap("stage0");

        InputHandler input = new InputHandler(player, this);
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

            case "stage2" -> {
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
                interactables.add(new Interactable(1100, 300, 70, 70,
                        "You look into the well and find an old diary", Interactable.EventType.ITEM, "well_diary"));
                interactables.add(new Interactable(1080, 690, 70, 60,
                        "Find items to move to next stages", Interactable.EventType.MAP_CHANGE, "village3"));
                
            }

            case "village" -> {
                // set spawn for village
                spawnX = 100;
                spawnY = 100;

                // 🏘 Village obstacles
                obstacles.add(new Platform(0, 0, 600, 80));
                obstacles.add(new Platform(680, 0, 1000, 90));
                obstacles.add(new Platform(0, 160, 200, 160));
                obstacles.add(new Platform(280, 160, 320, 160));
                obstacles.add(new Platform(680, 160, 1000, 160));
                obstacles.add(new Platform(0, 380, 160, 140));
                obstacles.add(new Platform(240, 400, 360, 120));
                obstacles.add(new Platform(0, 600, 600, 1000));
                obstacles.add(new Platform(920, 380, 1000, 130));
                obstacles.add(new Platform(1020, 380, 1000, 190));
                obstacles.add(new Platform(740, 520, 60, 60));

                // 🧓 Village interactables
                interactables.add(new Interactable(780, 80, 50, 50,
                        "your uncle greets you: 'Welcome, sen!,i see you didn't forget the fruit baskets. good boy. i need one more favour sen, you see i have been having a very strong headache for the past 3 days. Do your uncle a favour and get some herbs from the shopkeeper. Here is a coin", Interactable.EventType.ITEM, "Coin"));
                interactables.add(new Interactable(780, 80, 50, 50,
                        "your uncle greets you: 'Welcome, sen!,i see you didn't forget the fruit baskets. good boy. i need one more favour sen, you see i have been having a very strong headache for the past 3 days. Do your uncle a favour and get some herbs from the shopkeeper. Here is a coin", Interactable.EventType.MAP_CHANGE, "village1"));
                        interactables.add(new Interactable(560, 290, 50, 50,
                        "sorry kid, i am busy, come back next time", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(860, 470, 50, 50,
                        "The creature seems to be doing some dance", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(140, 570, 60, 60,
                        "The creature seems to be doing some dance", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(730, 510, 80, 80,
                        "The fountain is filled with coins, its a wishing fountain", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(100, 100, 50, 50,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "stage1"));
                interactables.add(new Interactable(600, 0, 80, 100,
                        "You arrive at the castle.", Interactable.EventType.MAP_CHANGE, "castle"));
                interactables.add(new Interactable(1120, 100, 100, 60,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "unknown"));
            }

            case "village1" -> {
                // set spawn for village
                spawnX = 780;
                spawnY = 90;

                // 🏘 Village obstacles
                obstacles.add(new Platform(0, 0, 600, 80));
                obstacles.add(new Platform(680, 0, 1000, 90));
                obstacles.add(new Platform(0, 160, 200, 160));
                obstacles.add(new Platform(280, 160, 320, 160));
                obstacles.add(new Platform(680, 160, 1000, 160));
                obstacles.add(new Platform(0, 380, 160, 140));
                obstacles.add(new Platform(240, 400, 360, 120));
                obstacles.add(new Platform(0, 600, 600, 1000));
                obstacles.add(new Platform(920, 380, 1000, 130));
                obstacles.add(new Platform(1020, 380, 1000, 190));
                obstacles.add(new Platform(740, 520, 60, 60));

                // 🧓 Village interactables
                interactables.add(new Interactable(780, 80, 50, 50,
                        "Did you get the herbs already sen?", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(560, 290, 50, 50,
                        "hi kid, you are sen right? oh your uncle wants some herbs for his headache huh, well i can't give it to you for free, if you can find my old diary maybe i will consider it. Ask around about it, maybe you might get some clues", Interactable.EventType.MAP_CHANGE, "village2"));
                interactables.add(new Interactable(860, 470, 50, 50,
                        "The creature seems to be doing some dance", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(140, 570, 60, 60,
                        "The creature seems to be doing some dance", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(730, 510, 80, 80,
                        "The fountain is filled with coins, its a wishing fountain", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(100, 100, 50, 50,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "stage1"));
                interactables.add(new Interactable(600, 0, 80, 100,
                        "You arrive at the castle.", Interactable.EventType.MAP_CHANGE, "castle"));
                interactables.add(new Interactable(1120, 100, 100, 60,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "unknown"));
            }


            case "village2" -> {
                // set spawn for village
                spawnX = 630;
                spawnY = 290;

                // 🏘 Village obstacles
                obstacles.add(new Platform(0, 0, 600, 80));
                obstacles.add(new Platform(680, 0, 1000, 90));
                obstacles.add(new Platform(0, 160, 200, 160));
                obstacles.add(new Platform(280, 160, 320, 160));
                obstacles.add(new Platform(680, 160, 1000, 160));
                obstacles.add(new Platform(0, 380, 160, 140));
                obstacles.add(new Platform(240, 400, 360, 120));
                obstacles.add(new Platform(0, 600, 600, 1000));
                obstacles.add(new Platform(920, 380, 1000, 130));
                obstacles.add(new Platform(1020, 380, 1000, 190));
                obstacles.add(new Platform(740, 520, 60, 60));

                // 🧓 Village interactables
                interactables.add(new Interactable(780, 80, 50, 50,
                        "Did you get the herbs already sen?", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(560, 290, 50, 50,
                        "You gotta find the diary first kid, then the herbs", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(860, 470, 50, 50,
                        "The creature mumbles 'The water answers all'", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(140, 570, 60, 60,
                        "The creature mumbles 'You have to wish for what you want'", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(730, 510, 80, 80,
                        "You toss the coin into the water and wish to find the diary, suddenly you hear a voice in your head 'check the well'", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(100, 100, 50, 50,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "stage2"));
                interactables.add(new Interactable(600, 0, 80, 100,
                        "You arrive at the castle.", Interactable.EventType.MAP_CHANGE, "castle"));
                interactables.add(new Interactable(1120, 100, 100, 60,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "unknown"));
            }

            case "village3" -> {
                // set spawn for village
                spawnX = 780;
                spawnY = 90;

                // 🏘 Village obstacles
                obstacles.add(new Platform(0, 0, 600, 80));
                obstacles.add(new Platform(680, 0, 1000, 90));
                obstacles.add(new Platform(0, 160, 200, 160));
                obstacles.add(new Platform(280, 160, 320, 160));
                obstacles.add(new Platform(680, 160, 1000, 160));
                obstacles.add(new Platform(0, 380, 160, 140));
                obstacles.add(new Platform(240, 400, 360, 120));
                obstacles.add(new Platform(0, 600, 600, 1000));
                obstacles.add(new Platform(920, 380, 1000, 130));
                obstacles.add(new Platform(1020, 380, 1000, 190));
                obstacles.add(new Platform(740, 520, 60, 60));

                // 🧓 Village interactables
                interactables.add(new Interactable(780, 80, 50, 50,
                        "Did you get the herbs already sen?", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(560, 290, 50, 50,
                        "Hey thanks kid, here are the herbs you wanted, good luck", Interactable.EventType.MAP_CHANGE, "village4"));
                interactables.add(new Interactable(860, 470, 50, 50,
                        "The creature seems to be doing some dance", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(140, 570, 60, 60,
                        "The creature seems to be doing some dance", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(730, 510, 80, 80,
                        "The fountain is filled with coins, its a wishing fountain", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(100, 100, 50, 50,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "stage1"));
                interactables.add(new Interactable(600, 0, 80, 100,
                        "You arrive at the castle.", Interactable.EventType.MAP_CHANGE, "castle"));
                interactables.add(new Interactable(1120, 100, 100, 60,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "unknown"));
            }

            case "village4" -> {
                // set spawn for village
                spawnX = 780;
                spawnY = 90;

                // 🏘 Village obstacles
                obstacles.add(new Platform(0, 0, 600, 80));
                obstacles.add(new Platform(680, 0, 1000, 90));
                obstacles.add(new Platform(0, 160, 200, 160));
                obstacles.add(new Platform(280, 160, 320, 160));
                obstacles.add(new Platform(680, 160, 1000, 160));
                obstacles.add(new Platform(0, 380, 160, 140));
                obstacles.add(new Platform(240, 400, 360, 120));
                obstacles.add(new Platform(0, 600, 600, 1000));
                obstacles.add(new Platform(920, 380, 1000, 130));
                obstacles.add(new Platform(1020, 380, 1000, 190));
                obstacles.add(new Platform(740, 520, 60, 60));

                // 🧓 Village interactables
                interactables.add(new Interactable(780, 80, 50, 50,
                        "Thank you sen, reliable as ever, i have been hiding something from you for a long time, here you go. This is a cooked fish, if you can figure out what you must do, great things await you.", Interactable.EventType.MAP_CHANGE, "village5"));
                interactables.add(new Interactable(560, 290, 50, 50,
                        "good luck kid", Interactable.EventType.MAP_CHANGE, "village4"));
                interactables.add(new Interactable(860, 470, 50, 50,
                        "The creature seems to be doing some dance", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(140, 570, 60, 60,
                        "The creature seems to be doing some dance", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(730, 510, 80, 80,
                        "The fountain is filled with coins, its a wishing fountain", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(100, 100, 50, 50,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "stage1"));
                interactables.add(new Interactable(600, 0, 80, 100,
                        "You arrive at the castle.", Interactable.EventType.MAP_CHANGE, "castle"));
                interactables.add(new Interactable(1120, 100, 100, 60,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "unknown"));
            }

            case "village5" -> {
                // set spawn for village
                spawnX = 780;
                spawnY = 90;

                // 🏘 Village obstacles
                obstacles.add(new Platform(0, 0, 600, 80));
                obstacles.add(new Platform(680, 0, 1000, 90));
                obstacles.add(new Platform(0, 160, 200, 160));
                obstacles.add(new Platform(280, 160, 320, 160));
                obstacles.add(new Platform(680, 160, 1000, 160));
                obstacles.add(new Platform(0, 380, 160, 140));
                obstacles.add(new Platform(240, 400, 360, 120));
                obstacles.add(new Platform(0, 600, 600, 1000));
                obstacles.add(new Platform(920, 380, 1000, 130));
                obstacles.add(new Platform(1020, 380, 1000, 190));
                obstacles.add(new Platform(740, 520, 60, 60));

                // 🧓 Village interactables
                interactables.add(new Interactable(780, 80, 50, 50,
                        "Good luck sen.", Interactable.EventType.MAP_CHANGE, "village5"));
                interactables.add(new Interactable(560, 290, 50, 50,
                        "good luck kid", Interactable.EventType.MAP_CHANGE, "village4"));
                interactables.add(new Interactable(860, 470, 50, 50,
                        "The creature mumbles 'give the fish to the one who expects presents'", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(140, 570, 60, 60,
                        "The creature mumbles 'good luck sen, great things await you'", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(730, 510, 80, 80,
                        "The fountain is filled with coins, its a wishing fountain", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(100, 100, 50, 50,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "stage1"));
                interactables.add(new Interactable(600, 0, 80, 100,
                        "You arrive at the castle.", Interactable.EventType.MAP_CHANGE, "castle"));
                interactables.add(new Interactable(1120, 100, 100, 60,
                        "You return to the path.", Interactable.EventType.MAP_CHANGE, "unknown"));
            }

            case "castle" -> {
                // set spawn for castle
                spawnX = 40;
                spawnY = 830;

                // 🏰 Castle obstacles
                obstacles.add(new Platform(0, 0, 420, 810));
                obstacles.add(new Platform(0, 0, 3000, 380));
                obstacles.add(new Platform(0, 880, 3000, 3000));
                obstacles.add(new Platform(840, 0, 3000, 3000));
                obstacles.add(new Platform(670, 480, 3000, 3000));
                obstacles.add(new Platform(0, 480, 600, 330));

                // 👑 Castle interactables
                interactables.add(new Interactable(590, 340, 70, 70,
                        "The castle doors are locked, they await the next king. You require a key to open the door.", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(40, 830, 50, 50,
                        "You return to the village.", Interactable.EventType.MAP_CHANGE, "village"));
            }

            case "castle1" -> {
                // set spawn for castle
                spawnX = 40;
                spawnY = 830;

                // 🏰 Castle obstacles
                obstacles.add(new Platform(0, 0, 420, 810));
                obstacles.add(new Platform(0, 0, 3000, 380));
                obstacles.add(new Platform(0, 880, 3000, 3000));
                obstacles.add(new Platform(840, 0, 3000, 3000));
                obstacles.add(new Platform(670, 480, 3000, 3000));
                obstacles.add(new Platform(0, 480, 600, 330));

                // 👑 Castle interactables
                interactables.add(new Interactable(590, 340, 70, 70,
                        "The doors open and you take your place as the next just ruler of the elint", Interactable.EventType.MAP_CHANGE, ""));
                interactables.add(new Interactable(40, 830, 50, 50,
                        "You return to the village.", Interactable.EventType.MAP_CHANGE, "village"));
            }

            case "unknown" -> {
                // set spawn for castle
                spawnX = 20;
                spawnY = 1090;

                // 🏰 Castle obstacles
                obstacles.add(new Platform(0, 1140, 3000, 3000));
                obstacles.add(new Platform(0, 0, 1220, 420));
                obstacles.add(new Platform(1500, 0, 3000, 3000));
                obstacles.add(new Platform(0, 0, 3000, 280));
                obstacles.add(new Platform(0, 0, 620, 840));
                obstacles.add(new Platform(0, 0, 600, 1040));
                obstacles.add(new Platform(700, 500, 3000, 3040));

                // 👑 Castle interactables
                interactables.add(new Interactable(1220, 280, 300, 300,
                        "The strange creature does not respond to you, it expects a gift", Interactable.EventType.DIALOGUE, ""));
                interactables.add(new Interactable(0, 1070, 70, 70,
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
        } //else {
           // g.setColor(new Color(0, 0, 0, 150));
            //g.fillRoundRect(50, 420, 700, 60, 12, 12);
            //g.setColor(Color.WHITE);
            //g.setFont(new Font("Consolas", Font.PLAIN, 16));
            //drawWrappedString(g, storyManager.getCurrentLine(), 70, 440, 660, 20);
        //}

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
