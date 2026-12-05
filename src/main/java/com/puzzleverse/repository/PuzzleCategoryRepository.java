package com.puzzleverse.repository;

import com.puzzleverse.entity.PuzzleCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PuzzleCategoryRepository extends JpaRepository<PuzzleCategory, Long> {
    Optional<PuzzleCategory> findByNameIgnoreCase(String name);
}
