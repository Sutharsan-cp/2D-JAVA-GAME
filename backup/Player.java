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
    private int width = 10, height = 10;
    private int speed;
    private HashMap<String, Image> sprites = new HashMap<>();

    private String direction = "down";
    private boolean movingUp, movingDown, movingLeft, movingRight;

    public Player(int startX, int startY, int speed, String spriteFolder) {
        this.x = startX;
        this.y = startY;
        this.speed = speed;

        // expect files: spriteFolder/player_up.png, player_down.png, player_left.png, player_right.png
        try {
            sprites.put("up", ImageIO.read(new File(spriteFolder + "/player_up.png")));
            sprites.put("down", ImageIO.read(new File(spriteFolder + "/player_down.png")));
            sprites.put("left", ImageIO.read(new File(spriteFolder + "/player_left.png")));
            sprites.put("right", ImageIO.read(new File(spriteFolder + "/player_right.png")));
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

    /**
     * Render using camera offsets (world -> screen).
     */
    public void render(Graphics2D g, int camX, int camY) {
        Image sprite = sprites.getOrDefault(direction, null);
        if (sprite != null) {
            g.drawImage(sprite, x - camX, y - camY, width, height, (ImageObserver) null);
        } else {
            g.setColor(Color.RED);
            g.fillRect(x - camX, y - camY, width, height);
        }
    }
}
