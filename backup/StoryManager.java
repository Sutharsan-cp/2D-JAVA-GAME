package game;

public class StoryManager {
    private String[] story = {
        "You wake up in a mysterious forest...",
        "A path leads north, deeper into the woods.",
        "You hear footsteps behind you...",
        "To be continued..."
    };
    private int storyIndex = 0;

    public void nextLine() {
        if (storyIndex < story.length - 1) {
            storyIndex++;
        }
    }

    public String getCurrentLine() {
        return story[storyIndex];
    }

    public void reset() {
        storyIndex = 0;
    }
}
