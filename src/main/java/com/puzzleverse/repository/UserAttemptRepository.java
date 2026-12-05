package com.puzzleverse.repository;

import com.puzzleverse.entity.UserAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserAttemptRepository extends JpaRepository<UserAttempt, Long> {

    boolean existsByAttemptToken(String attemptToken);

    boolean existsByUserIdAndPuzzleIdAndIsCorrectTrue(Long userId, Long puzzleId);

    List<UserAttempt> findTop10ByUserIdOrderByAttemptedAtDesc(Long userId);

    List<UserAttempt> findByUserIdOrderByAttemptedAtDesc(Long userId);

    @Query("SELECT DISTINCT a.puzzle.id FROM UserAttempt a WHERE a.user.id = :userId AND a.isCorrect = true")
    List<Long> findSolvedPuzzleIdsByUserId(@Param("userId") Long userId);

    @Query("""
        SELECT a.puzzle.category.name, COUNT(a)
        FROM UserAttempt a
        WHERE a.user.id = :userId AND a.isCorrect = true
        GROUP BY a.puzzle.category.name
        """)
    List<Object[]> countCorrectByCategory(@Param("userId") Long userId);

    @Query("""
        SELECT a.puzzle.difficulty, COUNT(a)
        FROM UserAttempt a
        WHERE a.user.id = :userId AND a.isCorrect = true
        GROUP BY a.puzzle.difficulty
        """)
    List<Object[]> countCorrectByDifficulty(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM UserAttempt a WHERE a.user.id = :userId AND a.isCorrect = true AND a.timeTakenSeconds <= :seconds")
    long countFastSolves(@Param("userId") Long userId, @Param("seconds") int seconds);

    @Query("SELECT COUNT(a) FROM UserAttempt a WHERE a.user.id = :userId AND a.isCorrect = true AND a.puzzle.difficulty = com.puzzleverse.entity.Difficulty.HARD")
    long countHardSolves(@Param("userId") Long userId);
}
