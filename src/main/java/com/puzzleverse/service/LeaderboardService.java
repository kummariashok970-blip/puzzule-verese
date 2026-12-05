package com.puzzleverse.service;

import com.puzzleverse.dto.LeaderboardEntryDto;
import com.puzzleverse.entity.Score;
import com.puzzleverse.repository.ScoreRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Computes ranked global leaderboard standings from persisted player scores.
 */
@Service
public class LeaderboardService {

    private final ScoreRepository scoreRepository;

    public LeaderboardService(ScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    public List<LeaderboardEntryDto> getGlobalLeaderboard() {
        List<Score> ordered = scoreRepository.findLeaderboardOrdered();
        List<LeaderboardEntryDto> entries = new ArrayList<>(ordered.size());

        int rank = 1;
        for (Score s : ordered) {
            entries.add(new LeaderboardEntryDto(
                    rank++,
                    s.getUser().getId(),
                    s.getUser().getUsername(),
                    s.getUser().getFullName(),
                    s.getUser().getAvatarColor(),
                    s.getTotalPoints(),
                    s.getPuzzlesSolved(),
                    s.getCorrectAnswers(),
                    s.getIncorrectAnswers(),
                    s.getAccuracyPercentage(),
                    s.getTotalTimeSeconds(),
                    s.getBestStreak()
            ));
        }
        return entries;
    }

    public List<LeaderboardEntryDto> getTopPlayers(int limit) {
        List<LeaderboardEntryDto> all = getGlobalLeaderboard();
        return all.subList(0, Math.min(limit, all.size()));
    }

    public int getUserRank(Long userId) {
        List<LeaderboardEntryDto> all = getGlobalLeaderboard();
        for (LeaderboardEntryDto entry : all) {
            if (entry.userId().equals(userId)) {
                return entry.rank();
            }
        }
        return 0;
    }
}
