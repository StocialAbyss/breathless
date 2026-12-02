package engine.game;

import engine.entity.Entity;

public class GameProgressionManager {

    public DifficultyLevel checkDifficultyProgression(
            DifficultyLevel currentDifficulty,
            float timeElapsed,
            boolean pendingReviveQuiz,
            DifficultyLevel pendingDifficulty) {

        if (pendingReviveQuiz || pendingDifficulty != null) {
            return null;
        }

        if (currentDifficulty == DifficultyLevel.EASY && timeElapsed >= 30f) {
            return DifficultyLevel.MEDIUM;
        }

        if (currentDifficulty == DifficultyLevel.MEDIUM && timeElapsed >= 60f) {
            return DifficultyLevel.HARD;
        }

        return null;
    }

    public ProgressionOutcome checkPlayerDeath(Entity player, boolean extraLifeUsed, boolean pendingReviveQuiz) {
        if (player == null) return ProgressionOutcome.NONE;
        if (player.getHealth() > 0) return ProgressionOutcome.NONE;

        player.setHealth(0);

        if (!extraLifeUsed && !pendingReviveQuiz) {
            return ProgressionOutcome.REVIVE_QUIZ;
        }

        return ProgressionOutcome.END_SCENE;
    }

    public enum ProgressionOutcome {
        NONE,
        REVIVE_QUIZ,
        END_SCENE
    }
}
