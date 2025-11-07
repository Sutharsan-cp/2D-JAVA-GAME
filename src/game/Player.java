package game;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.ImageObserver;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.HashMap;

public class Player {
    private int x, y;
    private int width = 30, height = 30; // slightly larger for better visibility
    private int speed;

    private HashMap<String, Image[]> sprites = new HashMap<>();
    private String direction = "down";

    private boolean movingUp, movingDown, movingLeft, movingRight;
    private boolean isMoving = false;

    // Animation state
    private int currentFrame = 0;
    private long lastFrameTime = 0;
    private static final int FRAME_DELAY = 150; // ms between frames

    public Player(int startX, int startY, int speed, String spriteFolder) {
        this.x = startX;
        this.y = startY;
        this.speed = speed;
        loadSprites(spriteFolder);
    }

    private void loadSprites(String spriteFolder) {
        try {
            // Load two-frame animations for each direction
            sprites.put("up", new Image[]{
                ImageIO.read(new File(spriteFolder + "/player_up1.png")),
                ImageIO.read(new File(spriteFolder + "/player_up2.png"))
            });
            sprites.put("down", new Image[]{
                ImageIO.read(new File(spriteFolder + "/player_down1.png")),
                ImageIO.read(new File(spriteFolder + "/player_down2.png"))
            });
            sprites.put("left", new Image[]{
                ImageIO.read(new File(spriteFolder + "/player_left1.png")),
                ImageIO.read(new File(spriteFolder + "/player_left2.png"))
            });
            sprites.put("right", new Image[]{
                ImageIO.read(new File(spriteFolder + "/player_right1.png")),
                ImageIO.read(new File(spriteFolder + "/player_right2.png"))
            });
        } catch (IOException e) {
            System.out.println("Error loading player sprites: " + e.getMessage());
        }
    }

    public void moveUp(boolean move) { movingUp = move; if (move) direction = "up"; }
    public void moveDown(boolean move) { movingDown = move; if (move) direction = "down"; }
    public void moveLeft(boolean move) { movingLeft = move; if (move) direction = "left"; }
    public void moveRight(boolean move) { movingRight = move; if (move) direction = "right"; }

    public void update(List<Platform> obstacles) {
        int newX = x;
        int newY = y;
        isMoving = movingUp || movingDown || movingLeft || movingRight;

        if (movingUp) newY -= speed;
        if (movingDown) newY += speed;
        if (movingLeft) newX -= speed;
        if (movingRight) newX += speed;

        Rectangle newBounds = new Rectangle(newX, newY, width, height);
        boolean collides = false;

        for (Platform wall : obstacles) {
            if (newBounds.intersects(wall.getBounds())) {
                collides = true;
                break;
            }
        }

        if (!collides) {
            x = newX;
            y = newY;
        }

        // Animate only when moving
        if (isMoving) {
            long now = System.currentTimeMillis();
            if (now - lastFrameTime > FRAME_DELAY) {
                currentFrame = (currentFrame + 1) % 2; // alternate between 0 and 1
                lastFrameTime = now;
            }
        } else {
            currentFrame = 0; // idle frame
        }
    }

    public void setPosition(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public void render(Graphics2D g, int camX, int camY) {
        Image[] frames = sprites.getOrDefault(direction, null);
        if (frames != null && frames[currentFrame] != null) {
            g.drawImage(frames[currentFrame], x - camX, y - camY, width, height, (ImageObserver) null);
        } else {
            g.setColor(Color.RED);
            g.fillRect(x - camX, y - camY, width, height);
        }
    }
}
