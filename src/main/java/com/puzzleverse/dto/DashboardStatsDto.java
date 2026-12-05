package com.puzzleverse.dto;

import java.util.Map;

/**
 * Aggregated analytics payload for the Player Dashboard charts.
 */
public record DashboardStatsDto(
        int totalPoints,
        int puzzlesSolved,
        int correctAnswers,
        int incorrectAnswers,
        int currentRank,
        int totalPlayers,
        double accuracyPercentage,
        int currentStreak,
        int bestStreak,
        int totalActivePuzzles,
        Map<String, Long> solvedByCategory,
        Map<String, Long> solvedByDifficulty
) {
}
