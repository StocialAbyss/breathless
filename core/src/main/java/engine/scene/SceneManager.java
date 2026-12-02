package engine.scene;

import java.util.HashMap;
import java.util.Map;

import engine.game.LeaderboardManager;

public class SceneManager {

    private final Map<String, Scene>  scenes             = new HashMap<>();
    private final LeaderboardManager  leaderboardManager = new LeaderboardManager();

    private Scene  activeScene;
    private String currentUsername   = "Guest";
    private String activeSceneName;
    private String previousSceneName;

    private boolean gridEnabled = true;
    private boolean darkTheme   = true;

    // Registration

    public void registerScene(String name, Scene scene) {
        if (name == null || scene == null) return;
        scenes.put(name, scene);
    }

    // Navigation
    public void setScene(String name) {
        Scene next = scenes.get(name);
        if (next == null) return;

        if (activeScene != null) activeScene.hide();

        if (activeSceneName != null && !activeSceneName.equals(name)) {
            previousSceneName = activeSceneName;
        }

        activeSceneName = name;
        activeScene     = next;
        activeScene.show();
    }

    public void update(float dt) {
        if (activeScene != null) activeScene.update(dt);
    }

    // Accessors

    public Scene  getActiveScene()        { return activeScene; }
    public Scene  getScene(String name)   { return scenes.get(name); }
    public LeaderboardManager getLeaderboardManager() { return leaderboardManager; }

    public String getCurrentUsername()    { return currentUsername; }
    public void   setCurrentUsername(String username) {
        currentUsername = (username == null || username.trim().isEmpty())
            ? "Guest" : username.trim();
    }

    public String getPreviousSceneName() { return previousSceneName; }
    public String getActiveSceneName()   { return activeSceneName; }

    public void    toggleGrid()    { gridEnabled = !gridEnabled; }
    public boolean isGridEnabled() { return gridEnabled; }
    public void    toggleTheme()   { darkTheme   = !darkTheme; }
    public boolean isDarkTheme()   { return darkTheme; }
}
