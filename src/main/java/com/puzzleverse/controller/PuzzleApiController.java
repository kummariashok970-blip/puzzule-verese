package com.puzzleverse.controller;

import com.puzzleverse.dto.SolveResultResponse;
import com.puzzleverse.dto.SolveSubmissionRequest;
import com.puzzleverse.entity.Difficulty;
import com.puzzleverse.entity.Puzzle;
import com.puzzleverse.service.PuzzleService;
import com.puzzleverse.service.PuzzleSolveService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for searching puzzles and submitting timed puzzle answers.
 */
@RestController
@RequestMapping("/api/puzzles")
public class PuzzleApiController {

    private final PuzzleService puzzleService;
    private final PuzzleSolveService solveService;

    public PuzzleApiController(PuzzleService puzzleService, PuzzleSolveService solveService) {
        this.puzzleService = puzzleService;
        this.solveService = solveService;
    }

    @GetMapping
    public List<Map<String, Object>> searchPuzzlesApi(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) Long categoryId) {
        return puzzleService.searchPuzzles(keyword, difficulty, categoryId).stream()
                .map(this::toSummaryMap)
                .toList();
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<SolveResultResponse> submitAnswer(
            @PathVariable Long id,
            @Valid @RequestBody SolveSubmissionRequest request,
            Authentication authentication,
            HttpSession session) {
        String sessionKey = PuzzleController.SESSION_START_PREFIX + id + "_" + request.getAttemptToken();
        Object startAttr = session.getAttribute(sessionKey);
        Long serverStartTimeMs = (startAttr instanceof Long val) ? val : null;
        session.removeAttribute(sessionKey);

        SolveResultResponse result = solveService.submitAnswer(
                id,
                authentication.getName(),
                request,
                serverStartTimeMs
        );
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> toSummaryMap(Puzzle p) {
        return Map.of(
                "id", p.getId(),
                "title", p.getTitle(),
                "difficulty", p.getDifficulty().name(),
                "basePoints", p.getBasePoints(),
                "timeLimitSeconds", p.getTimeLimitSeconds(),
                "category", p.getCategory().getName(),
                "daily", p.isDaily()
        );
    }
}
