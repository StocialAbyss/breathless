package engine.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

public class LeaderboardManager {
    private static final String FILE_NAME = "leaderboard.csv";
    private final List<LeaderboardEntry> entries = new ArrayList<>();

    public LeaderboardManager() {
        load();
    }

    public synchronized void addEntry(String username, int survivalSeconds, String difficulty) {
        entries.add(new LeaderboardEntry(sanitize(username), survivalSeconds, sanitize(difficulty)));
        sortEntries();
        save();
    }

    public synchronized List<LeaderboardEntry> getTopEntries(int limit) {
        sortEntries();
        int size = Math.min(Math.max(limit, 0), entries.size());
        return new ArrayList<>(entries.subList(0, size));
    }

    public synchronized int getRank(String username, int survivalSeconds, String difficulty) {
        sortEntries();
        String safeUser = sanitize(username);
        String safeDifficulty = sanitize(difficulty);
        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry entry = entries.get(i);
            if (entry.getSurvivalSeconds() == survivalSeconds
                    && entry.getUsername().equalsIgnoreCase(safeUser)
                    && entry.getDifficulty().equalsIgnoreCase(safeDifficulty)) {
                return i + 1;
            }
        }
        return entries.size() + 1;
    }

    private void sortEntries() {
        entries.sort(Comparator.comparingInt(LeaderboardEntry::getSurvivalSeconds).reversed()
                .thenComparing(LeaderboardEntry::getUsername, String.CASE_INSENSITIVE_ORDER));
    }

    private void load() {
        entries.clear();
        FileHandle file = Gdx.files.local(FILE_NAME);
        if (!file.exists()) return;

        String text = file.readString("UTF-8");
        if (text == null || text.trim().isEmpty()) return;

        String[] lines = text.split("\r?\n");
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) continue;
            String[] parts = line.split(",", -1);
            if (parts.length < 3) continue;
            try {
                int secs = Integer.parseInt(parts[1].trim());
                entries.add(new LeaderboardEntry(parts[0].trim(), secs, parts[2].trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        sortEntries();
    }

    private void save() {
        StringBuilder sb = new StringBuilder();
        for (LeaderboardEntry entry : entries) {
            sb.append(sanitize(entry.getUsername())).append(',')
              .append(entry.getSurvivalSeconds()).append(',')
              .append(sanitize(entry.getDifficulty())).append('\n');
        }
        Gdx.files.local(FILE_NAME).writeString(sb.toString(), false, "UTF-8");
    }

    private String sanitize(String input) {
        if (input == null) return "Guest";
        String cleaned = input.replace(',', ' ').replace('\n', ' ').replace('\r', ' ').trim();
        return cleaned.isEmpty() ? "Guest" : cleaned;
    }
}
