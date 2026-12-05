package com.puzzleverse.service;

import com.puzzleverse.dto.PuzzleFormRequest;
import com.puzzleverse.entity.Difficulty;
import com.puzzleverse.entity.Puzzle;
import com.puzzleverse.entity.PuzzleCategory;
import com.puzzleverse.exception.ResourceNotFoundException;
import com.puzzleverse.repository.PuzzleCategoryRepository;
import com.puzzleverse.repository.PuzzleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Handles puzzle CRUD, filtering, searching, and daily challenge selection.
 */
@Service
public class PuzzleService {

    private final PuzzleRepository puzzleRepository;
    private final PuzzleCategoryRepository categoryRepository;

    public PuzzleService(PuzzleRepository puzzleRepository,
                         PuzzleCategoryRepository categoryRepository) {
        this.puzzleRepository = puzzleRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<PuzzleCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Puzzle> getAllActivePuzzles() {
        return puzzleRepository.findByActiveTrueOrderByCreatedAtDesc();
    }

    public List<Puzzle> getAllPuzzlesForAdmin() {
        return puzzleRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Puzzle> searchPuzzles(String keyword, Difficulty difficulty, Long categoryId) {
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return puzzleRepository.searchActivePuzzles(cleanKeyword, difficulty, categoryId);
    }

    public Puzzle getPuzzleById(Long id) {
        return puzzleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Puzzle not found with ID: " + id));
    }

    public Puzzle getDailyPuzzle() {
        return puzzleRepository.findFirstByIsDailyTrueAndActiveTrueOrderByDailyDateDescIdDesc()
                .orElseGet(() -> {
                    List<Puzzle> all = puzzleRepository.findByActiveTrueOrderByCreatedAtDesc();
                    if (all.isEmpty()) {
                        throw new ResourceNotFoundException("No active puzzles available yet.");
                    }
                    int index = LocalDate.now().getDayOfYear() % all.size();
                    return all.get(index);
                });
    }

    public long countActivePuzzles() {
        return puzzleRepository.countByActiveTrue();
    }

    @Transactional
    public Puzzle createPuzzle(PuzzleFormRequest form) {
        Puzzle puzzle = new Puzzle();
        applyFormToEntity(form, puzzle);
        return puzzleRepository.save(puzzle);
    }

    @Transactional
    public Puzzle updatePuzzle(Long id, PuzzleFormRequest form) {
        Puzzle puzzle = getPuzzleById(id);
        applyFormToEntity(form, puzzle);
        return puzzleRepository.save(puzzle);
    }

    @Transactional
    public void deletePuzzle(Long id) {
        Puzzle puzzle = getPuzzleById(id);
        puzzleRepository.delete(puzzle);
    }

    public PuzzleFormRequest toFormRequest(Puzzle puzzle) {
        PuzzleFormRequest form = new PuzzleFormRequest();
        form.setId(puzzle.getId());
        form.setTitle(puzzle.getTitle());
        form.setQuestion(puzzle.getQuestion());
        form.setOptionA(puzzle.getOptionA());
        form.setOptionB(puzzle.getOptionB());
        form.setOptionC(puzzle.getOptionC());
        form.setOptionD(puzzle.getOptionD());
        form.setCorrectOption(puzzle.getCorrectOption());
        form.setExplanation(puzzle.getExplanation());
        form.setDifficulty(puzzle.getDifficulty());
        form.setCategoryId(puzzle.getCategory().getId());
        form.setTimeLimitSeconds(puzzle.getTimeLimitSeconds());
        form.setDaily(puzzle.isDaily());
        form.setActive(puzzle.isActive());
        return form;
    }

    private void applyFormToEntity(PuzzleFormRequest form, Puzzle puzzle) {
        PuzzleCategory category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + form.getCategoryId()));

        if (form.isDaily()) {
            List<Puzzle> existingDailies = puzzleRepository.findAll();
            for (Puzzle other : existingDailies) {
                if (other.isDaily() && (puzzle.getId() == null || !other.getId().equals(puzzle.getId()))) {
                    other.setDaily(false);
                    puzzleRepository.save(other);
                }
            }
            puzzle.setDailyDate(LocalDate.now());
        } else {
            puzzle.setDailyDate(null);
        }

        puzzle.setTitle(form.getTitle().trim());
        puzzle.setQuestion(form.getQuestion().trim());
        puzzle.setOptionA(form.getOptionA().trim());
        puzzle.setOptionB(form.getOptionB().trim());
        puzzle.setOptionC(form.getOptionC().trim());
        puzzle.setOptionD(form.getOptionD().trim());
        puzzle.setCorrectOption(form.getCorrectOption().trim().toUpperCase());
        puzzle.setExplanation(form.getExplanation() != null ? form.getExplanation().trim() : "");
        puzzle.setDifficulty(form.getDifficulty());
        puzzle.setBasePoints(form.getDifficulty().getBasePoints());
        puzzle.setCategory(category);
        puzzle.setTimeLimitSeconds(form.getTimeLimitSeconds());
        puzzle.setDaily(form.isDaily());
        puzzle.setActive(form.isActive());
    }
}
