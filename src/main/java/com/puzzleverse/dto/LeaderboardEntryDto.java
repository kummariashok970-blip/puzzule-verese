package com.puzzleverse.dto;

/**
 * Projection DTO for global leaderboard entries.
 */
public record LeaderboardEntryDto(
        int rank,
        Long userId,
        String username,
        String fullName,
        String avatarColor,
        int totalPoints,
        int puzzlesSolved,
        int correctAnswers,
        int incorrectAnswers,
        double accuracy,
        long totalTimeSeconds,
        int bestStreak
) {
}
