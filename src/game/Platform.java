package game;

import java.awt.*;

public class Platform {
    private int x, y, width, height;

    public Platform(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    /**
     * Render with camera offsets so world-to-screen conversion is handled by caller.
     */
    public void render(Graphics2D g, int camX, int camY) {
        //g.setColor(new Color(255, 0, 255, 60));
        //g.fillRect(x - camX, y - camY, width, height);
    }
}
