package com.puzzleverse.service;

import com.puzzleverse.dto.BadgeDto;
import com.puzzleverse.dto.DashboardStatsDto;
import com.puzzleverse.entity.Difficulty;
import com.puzzleverse.entity.PuzzleCategory;
import com.puzzleverse.entity.Score;
import com.puzzleverse.entity.User;
import com.puzzleverse.entity.UserAttempt;
import com.puzzleverse.repository.PuzzleCategoryRepository;
import com.puzzleverse.repository.ScoreRepository;
import com.puzzleverse.repository.UserAttemptRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregates player analytics, chart breakdowns, and recent activity.
 */
@Service
public class DashboardService {

    private final UserService userService;
    private final ScoreRepository scoreRepository;
    private final UserAttemptRepository attemptRepository;
    private final PuzzleCategoryRepository categoryRepository;
    private final LeaderboardService leaderboardService;
    private final PuzzleService puzzleService;
    private final AchievementService achievementService;

    public DashboardService(UserService userService,
                            ScoreRepository scoreRepository,
                            UserAttemptRepository attemptRepository,
                            PuzzleCategoryRepository categoryRepository,
                            LeaderboardService leaderboardService,
                            PuzzleService puzzleService,
                            AchievementService achievementService) {
        this.userService = userService;
        this.scoreRepository = scoreRepository;
        this.attemptRepository = attemptRepository;
        this.categoryRepository = categoryRepository;
        this.leaderboardService = leaderboardService;
        this.puzzleService = puzzleService;
        this.achievementService = achievementService;
    }

    public DashboardStatsDto getPlayerStats(String username) {
        User user = userService.getByUsername(username);
        Score score = scoreRepository.findByUserId(user.getId())
                .orElseGet(() -> scoreRepository.save(new Score(user)));

        Map<String, Long> categoryMap = new LinkedHashMap<>();
        for (PuzzleCategory cat : categoryRepository.findAll()) {
            categoryMap.put(cat.getName(), 0L);
        }
        for (Object[] row : attemptRepository.countCorrectByCategory(user.getId())) {
            categoryMap.put((String) row[0], (Long) row[1]);
        }

        Map<String, Long> difficultyMap = new LinkedHashMap<>();
        for (Difficulty diff : Difficulty.values()) {
            difficultyMap.put(diff.getDisplayName(), 0L);
        }
        for (Object[] row : attemptRepository.countCorrectByDifficulty(user.getId())) {
            Difficulty diff = (Difficulty) row[0];
            difficultyMap.put(diff.getDisplayName(), (Long) row[1]);
        }

        int rank = leaderboardService.getUserRank(user.getId());
        int totalPlayers = leaderboardService.getGlobalLeaderboard().size();
        int activePuzzles = (int) puzzleService.countActivePuzzles();

        return new DashboardStatsDto(
                score.getTotalPoints(),
                score.getPuzzlesSolved(),
                score.getCorrectAnswers(),
                score.getIncorrectAnswers(),
                rank,
                totalPlayers,
                score.getAccuracyPercentage(),
                score.getCurrentStreak(),
                score.getBestStreak(),
                activePuzzles,
                categoryMap,
                difficultyMap
        );
    }

    public List<UserAttempt> getRecentActivity(String username) {
        User user = userService.getByUsername(username);
        return attemptRepository.findTop10ByUserIdOrderByAttemptedAtDesc(user.getId());
    }

    public List<Long> getSolvedPuzzleIds(String username) {
        User user = userService.getByUsername(username);
        return attemptRepository.findSolvedPuzzleIdsByUserId(user.getId());
    }

    public List<BadgeDto> getPlayerBadges(String username) {
        User user = userService.getByUsername(username);
        Score score = scoreRepository.findByUserId(user.getId())
                .orElseGet(() -> new Score(user));
        return achievementService.getBadgesForUser(user.getId(), score);
    }
}
