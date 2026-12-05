package com.puzzleverse.entity;

/**
 * Puzzle difficulty tiers with their fixed base point awards.
 */
public enum Difficulty {
    EASY("Easy", 10),
    MEDIUM("Medium", 20),
    HARD("Hard", 30);

    private final String displayName;
    private final int basePoints;

    Difficulty(String displayName, int basePoints) {
        this.displayName = displayName;
        this.basePoints = basePoints;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getBasePoints() {
        return basePoints;
    }
}
