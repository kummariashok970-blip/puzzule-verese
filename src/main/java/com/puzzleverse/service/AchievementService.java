package com.puzzleverse.service;

import com.puzzleverse.dto.BadgeDto;
import com.puzzleverse.entity.Score;
import com.puzzleverse.repository.UserAttemptRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Evaluates achievement badges dynamically from player performance data.
 */
@Service
public class AchievementService {

    private final UserAttemptRepository attemptRepository;

    public AchievementService(UserAttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    public List<BadgeDto> getBadgesForUser(Long userId, Score score) {
        long fastSolves = attemptRepository.countFastSolves(userId, 15);
        long hardSolves = attemptRepository.countHardSolves(userId);
        int totalAttempts = score.getCorrectAnswers() + score.getIncorrectAnswers();

        return List.of(
                new BadgeDto(
                        "first-solve",
                        "First Victory",
                        "Solve your very first puzzle correctly.",
                        "bi-trophy-fill",
                        "badge-gold",
                        score.getPuzzlesSolved() >= 1
                ),
                new BadgeDto(
                        "speed-demon",
                        "Speed Thinker",
                        "Solve any puzzle correctly within 15 seconds.",
                        "bi-lightning-charge-fill",
                        "badge-blue",
                        fastSolves >= 1
                ),
                new BadgeDto(
                        "streak-3",
                        "Hot Streak",
                        "Reach a streak of 3 correct answers in a row.",
                        "bi-fire",
                        "badge-purple",
                        score.getBestStreak() >= 3
                ),
                new BadgeDto(
                        "hardcore",
                        "Master Tactician",
                        "Conquer at least one Hard difficulty puzzle.",
                        "bi-gem",
                        "badge-indigo",
                        hardSolves >= 1
                ),
                new BadgeDto(
                        "century",
                        "Century Club",
                        "Accumulate 100 or more total points.",
                        "bi-stars",
                        "badge-gold",
                        score.getTotalPoints() >= 100
                ),
                new BadgeDto(
                        "precision",
                        "Sharp Accuracy",
                        "Maintain 80%+ accuracy across at least 3 attempts.",
                        "bi-bullseye",
                        "badge-emerald",
                        totalAttempts >= 3 && score.getAccuracyPercentage() >= 80.0
                )
        );
    }
}
