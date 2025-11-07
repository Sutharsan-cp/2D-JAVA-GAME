package game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class InputHandler implements KeyListener {
    private Player player;
    private StoryManager storyManager;
    private GameCanvas canvas;

    public InputHandler(Player player, StoryManager storyManager, GameCanvas canvas) {
        this.player = player;
        this.storyManager = storyManager;
        this.canvas = canvas;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_W) player.moveUp(true);
        if (key == KeyEvent.VK_S) player.moveDown(true);
        if (key == KeyEvent.VK_A) player.moveLeft(true);
        if (key == KeyEvent.VK_D) player.moveRight(true);

        if (key == KeyEvent.VK_SPACE) storyManager.nextLine();
        if (key == KeyEvent.VK_E) canvas.tryInteraction();  // action key
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_W) player.moveUp(false);
        if (key == KeyEvent.VK_S) player.moveDown(false);
        if (key == KeyEvent.VK_A) player.moveLeft(false);
        if (key == KeyEvent.VK_D) player.moveRight(false);
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
