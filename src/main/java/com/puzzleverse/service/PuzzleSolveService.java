package com.puzzleverse.service;

import com.puzzleverse.dto.SolveResultResponse;
import com.puzzleverse.dto.SolveSubmissionRequest;
import com.puzzleverse.entity.Puzzle;
import com.puzzleverse.entity.Score;
import com.puzzleverse.entity.User;
import com.puzzleverse.entity.UserAttempt;
import com.puzzleverse.repository.ScoreRepository;
import com.puzzleverse.repository.UserAttemptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Validates puzzle answers, computes base + speed + daily bonuses,
 * prevents duplicate scoring, and persists attempts and aggregate scores.
 */
@Service
public class PuzzleSolveService {

    private final PuzzleService puzzleService;
    private final UserService userService;
    private final ScoreRepository scoreRepository;
    private final UserAttemptRepository attemptRepository;
    private final LeaderboardService leaderboardService;

    public PuzzleSolveService(PuzzleService puzzleService,
                              UserService userService,
                              ScoreRepository scoreRepository,
                              UserAttemptRepository attemptRepository,
                              LeaderboardService leaderboardService) {
        this.puzzleService = puzzleService;
        this.userService = userService;
        this.scoreRepository = scoreRepository;
        this.attemptRepository = attemptRepository;
        this.leaderboardService = leaderboardService;
    }

    public boolean hasUserSolvedPuzzle(Long userId, Long puzzleId) {
        return attemptRepository.existsByUserIdAndPuzzleIdAndIsCorrectTrue(userId, puzzleId);
    }

    @Transactional
    public SolveResultResponse submitAnswer(Long puzzleId,
                                            String username,
                                            SolveSubmissionRequest request,
                                            Long serverStartTimeMs) {
        User user = userService.getByUsername(username);
        Puzzle puzzle = puzzleService.getPuzzleById(puzzleId);

        Score score = scoreRepository.findByUserId(user.getId())
                .orElseGet(() -> scoreRepository.save(new Score(user)));

        // Guard 1: Prevent duplicate submission for the exact same attempt token (e.g., double-click or replay)
        if (attemptRepository.existsByAttemptToken(request.getAttemptToken())) {
            SolveResultResponse dup = new SolveResultResponse();
            dup.setCorrect(false);
            dup.setDuplicatePrevented(true);
            dup.setMessage("This attempt has already been submitted. Duplicate scoring is not allowed.");
            dup.setSelectedOption(request.getSelectedOption());
            dup.setCorrectOption(puzzle.getCorrectOption());
            dup.setCorrectOptionText(puzzle.getOptionText(puzzle.getCorrectOption()));
            dup.setExplanation(puzzle.getExplanation());
            dup.setUpdatedTotalPoints(score.getTotalPoints());
            dup.setCurrentRank(leaderboardService.getUserRank(user.getId()));
            dup.setCurrentStreak(score.getCurrentStreak());
            return dup;
        }

        int timeTaken = computeElapsedSeconds(serverStartTimeMs, request.getClientElapsedSeconds());
        String selected = request.getSelectedOption().trim().toUpperCase();
        boolean isCorrect = selected.equalsIgnoreCase(puzzle.getCorrectOption());
        boolean alreadySolvedBefore = attemptRepository.existsByUserIdAndPuzzleIdAndIsCorrectTrue(user.getId(), puzzleId);

        int basePointsEarned = 0;
        int bonusPointsEarned = 0;
        boolean duplicatePrevented = false;
        String feedbackMessage;

        if (alreadySolvedBefore) {
            // Guard 2: User already solved this puzzle correctly before -> practice mode, 0 duplicate points
            duplicatePrevented = true;
            feedbackMessage = isCorrect
                    ? "Correct! You already solved this puzzle earlier, so 0 duplicate points were awarded."
                    : "Incorrect! Remember you already solved this puzzle earlier (no points deducted).";
        } else if (isCorrect) {
            basePointsEarned = puzzle.getDifficulty().getBasePoints();
            bonusPointsEarned = calculateBonusPoints(timeTaken, puzzle.isDaily());
            int totalAwarded = basePointsEarned + bonusPointsEarned;

            score.setTotalPoints(score.getTotalPoints() + totalAwarded);
            score.setPuzzlesSolved(score.getPuzzlesSolved() + 1);
            score.setCorrectAnswers(score.getCorrectAnswers() + 1);
            score.setTotalTimeSeconds(score.getTotalTimeSeconds() + timeTaken);
            score.setCurrentStreak(score.getCurrentStreak() + 1);
            if (score.getCurrentStreak() > score.getBestStreak()) {
                score.setBestStreak(score.getCurrentStreak());
            }
            scoreRepository.save(score);

            feedbackMessage = bonusPointsEarned > 0
                    ? String.format("Awesome! You earned %d base points + %d bonus points!", basePointsEarned, bonusPointsEarned)
                    : String.format("Correct! You earned %d points.", basePointsEarned);
        } else {
            score.setIncorrectAnswers(score.getIncorrectAnswers() + 1);
            score.setTotalTimeSeconds(score.getTotalTimeSeconds() + timeTaken);
            score.setCurrentStreak(0);
            scoreRepository.save(score);

            feedbackMessage = "Not quite right! Review the explanation below and try another puzzle.";
        }

        UserAttempt attempt = new UserAttempt();
        attempt.setUser(user);
        attempt.setPuzzle(puzzle);
        attempt.setSelectedOption(selected);
        attempt.setCorrect(isCorrect);
        attempt.setTimeTakenSeconds(timeTaken);
        attempt.setPointsEarned(basePointsEarned + bonusPointsEarned);
        attempt.setBonusPoints(bonusPointsEarned);
        attempt.setAttemptToken(request.getAttemptToken());
        attemptRepository.save(attempt);

        SolveResultResponse response = new SolveResultResponse();
        response.setCorrect(isCorrect);
        response.setDuplicatePrevented(duplicatePrevented);
        response.setMessage(feedbackMessage);
        response.setSelectedOption(selected);
        response.setCorrectOption(puzzle.getCorrectOption());
        response.setCorrectOptionText(puzzle.getOptionText(puzzle.getCorrectOption()));
        response.setExplanation(puzzle.getExplanation());
        response.setBasePointsEarned(basePointsEarned);
        response.setBonusPointsEarned(bonusPointsEarned);
        response.setTotalPointsEarned(basePointsEarned + bonusPointsEarned);
        response.setTimeTakenSeconds(timeTaken);
        response.setUpdatedTotalPoints(score.getTotalPoints());
        response.setCurrentRank(leaderboardService.getUserRank(user.getId()));
        response.setCurrentStreak(score.getCurrentStreak());
        return response;
    }

    private int computeElapsedSeconds(Long serverStartTimeMs, int clientElapsedSeconds) {
        if (serverStartTimeMs != null) {
            long serverSeconds = Math.max(1L, (System.currentTimeMillis() - serverStartTimeMs) / 1000L);
            return (int) Math.min(serverSeconds, 3600L);
        }
        return Math.max(1, Math.min(clientElapsedSeconds, 3600));
    }

    private int calculateBonusPoints(int timeTakenSeconds, boolean isDaily) {
        int speedBonus;
        if (timeTakenSeconds <= 15) {
            speedBonus = 10;
        } else if (timeTakenSeconds <= 30) {
            speedBonus = 5;
        } else if (timeTakenSeconds <= 45) {
            speedBonus = 2;
        } else {
            speedBonus = 0;
        }
        int dailyBonus = isDaily ? 5 : 0;
        return speedBonus + dailyBonus;
    }
}
