package engine.game;

public final class DifficultyConfig {

    public final int smokers;
    public final int vapers;
    public final int kpods;

    private DifficultyConfig(int smokers, int vapers, int kpods) {
        this.smokers = smokers;
        this.vapers  = vapers;
        this.kpods   = kpods;
    }

    public static DifficultyConfig forLevel(DifficultyLevel level) {
        if (level == null) return new DifficultyConfig(0, 0, 0);
        switch (level) {
            case EASY:   return new DifficultyConfig(3, 2, 1);
            case MEDIUM: return new DifficultyConfig(6, 3, 2);
            case HARD:   return new DifficultyConfig(9, 5, 3);
            default:     return new DifficultyConfig(0, 0, 0);
        }
    }
}
