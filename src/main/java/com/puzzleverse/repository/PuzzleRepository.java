package com.puzzleverse.repository;

import com.puzzleverse.entity.Difficulty;
import com.puzzleverse.entity.Puzzle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PuzzleRepository extends JpaRepository<Puzzle, Long> {

    List<Puzzle> findByActiveTrueOrderByCreatedAtDesc();

    List<Puzzle> findAllByOrderByCreatedAtDesc();

    Optional<Puzzle> findFirstByIsDailyTrueAndActiveTrueOrderByDailyDateDescIdDesc();

    long countByActiveTrue();

    long countByDifficultyAndActiveTrue(Difficulty difficulty);

    @Query("""
        SELECT p FROM Puzzle p
        WHERE p.active = true
          AND (:keyword IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.question) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:difficulty IS NULL OR p.difficulty = :difficulty)
          AND (:categoryId IS NULL OR p.category.id = :categoryId)
        ORDER BY p.isDaily DESC, p.difficulty ASC, p.id ASC
        """)
    List<Puzzle> searchActivePuzzles(
            @Param("keyword") String keyword,
            @Param("difficulty") Difficulty difficulty,
            @Param("categoryId") Long categoryId
    );
}
