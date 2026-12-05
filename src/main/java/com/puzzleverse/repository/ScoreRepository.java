package com.puzzleverse.repository;

import com.puzzleverse.entity.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    Optional<Score> findByUserId(Long userId);

    @Query("""
        SELECT s FROM Score s
        JOIN FETCH s.user u
        WHERE u.enabled = true AND u.role = com.puzzleverse.entity.Role.USER
        ORDER BY s.totalPoints DESC, s.puzzlesSolved DESC, s.totalTimeSeconds ASC, u.id ASC
        """)
    List<Score> findLeaderboardOrdered();
}
