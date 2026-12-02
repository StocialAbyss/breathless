package engine.game;

public class LeaderboardEntry {
    private final String username;
    private final int survivalSeconds;
    private final String difficulty;

    public LeaderboardEntry(String username, int survivalSeconds, String difficulty) {
        this.username = username == null || username.trim().isEmpty() ? "Guest" : username.trim();
        this.survivalSeconds = Math.max(0, survivalSeconds);
        this.difficulty = difficulty == null || difficulty.trim().isEmpty() ? "Easy" : difficulty.trim();
    }

    public String getUsername() {
        return username;
    }

    public int getSurvivalSeconds() {
        return survivalSeconds;
    }

    public String getDifficulty() {
        return difficulty;
    }
}
