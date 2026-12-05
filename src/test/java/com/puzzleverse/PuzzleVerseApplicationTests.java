package com.puzzleverse;

import com.puzzleverse.dto.RegisterRequest;
import com.puzzleverse.dto.SolveResultResponse;
import com.puzzleverse.dto.SolveSubmissionRequest;
import com.puzzleverse.entity.Puzzle;
import com.puzzleverse.service.LeaderboardService;
import com.puzzleverse.service.PuzzleService;
import com.puzzleverse.service.PuzzleSolveService;
import com.puzzleverse.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PuzzleVerseApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private PuzzleService puzzleService;

    @Autowired
    private PuzzleSolveService puzzleSolveService;

    @Autowired
    private LeaderboardService leaderboardService;

    @Test
    void contextLoadsAndSeedDataExists() {
        assertThat(puzzleService.countActivePuzzles()).isGreaterThanOrEqualTo(15);
        assertThat(leaderboardService.getGlobalLeaderboard()).isNotEmpty();
    }

    @Test
    void registerSolveAndPreventDuplicateScoring() {
        RegisterRequest reg = new RegisterRequest();
        reg.setFullName("Test Challenger");
        reg.setUsername("test_solver_" + System.nanoTime());
        reg.setEmail("solver_" + System.nanoTime() + "@puzzleverse.edu");
        reg.setPassword("secret123");
        reg.setConfirmPassword("secret123");

        var user = userService.registerPlayer(reg);
        Puzzle puzzle = puzzleService.getAllActivePuzzles().get(0);

        SolveSubmissionRequest first = new SolveSubmissionRequest();
        first.setSelectedOption(puzzle.getCorrectOption());
        first.setClientElapsedSeconds(10);
        first.setAttemptToken(UUID.randomUUID().toString());

        SolveResultResponse firstRes = puzzleSolveService.submitAnswer(
                puzzle.getId(), user.getUsername(), first, System.currentTimeMillis() - 10_000L);

        assertThat(firstRes.isCorrect()).isTrue();
        assertThat(firstRes.isDuplicatePrevented()).isFalse();
        assertThat(firstRes.getTotalPointsEarned()).isGreaterThanOrEqualTo(puzzle.getBasePoints());

        // Attempt 2 on same puzzle with a new token -> practice mode, 0 duplicate points
        SolveSubmissionRequest second = new SolveSubmissionRequest();
        second.setSelectedOption(puzzle.getCorrectOption());
        second.setClientElapsedSeconds(5);
        second.setAttemptToken(UUID.randomUUID().toString());

        SolveResultResponse secondRes = puzzleSolveService.submitAnswer(
                puzzle.getId(), user.getUsername(), second, System.currentTimeMillis() - 5_000L);

        assertThat(secondRes.isDuplicatePrevented()).isTrue();
        assertThat(secondRes.getTotalPointsEarned()).isZero();
        assertThat(secondRes.getUpdatedTotalPoints()).isEqualTo(firstRes.getUpdatedTotalPoints());
    }
}
