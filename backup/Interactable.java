package game;

import java.awt.*;
import java.awt.image.ImageObserver;

public class Interactable {
    public enum EventType {
        DIALOGUE,
        MAP_CHANGE,
        ITEM
    }

    private int x, y, width, height;
    private String message;
    private EventType type;
    private String data; // e.g. next map name or item name
    private boolean active = true;

    public Interactable(int x, int y, int width, int height, String message, EventType type, String data) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.message = message;
        this.type = type;
        this.data = data;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean canInteract(Rectangle playerBounds) {
        return active && playerBounds.intersects(getBounds());
    }

    public EventType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public String getData() {
        return data;
    }

    public void deactivate() {
        active = false;
    }

    /**
     * Render highlights or icon for this interactable with camera offsets.
     * Keeps it unobtrusive: semi-transparent yellow box.
     */
    public void render(Graphics2D g, int camX, int camY) {
        if (!active) return;
        g.setColor(new Color(255, 255, 0, 60));
        g.fillRect(x - camX, y - camY, width, height);

        // optional small indicator (like a sparkle) — disabled by default
        // g.setColor(Color.YELLOW);
        // g.fillOval(x - camX + width/4, y - camY + height/4, width/2, height/2);
    }
}
