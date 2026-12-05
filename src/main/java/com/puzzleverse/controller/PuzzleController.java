package com.puzzleverse.controller;

import com.puzzleverse.entity.Difficulty;
import com.puzzleverse.entity.Puzzle;
import com.puzzleverse.entity.User;
import com.puzzleverse.service.DashboardService;
import com.puzzleverse.service.PuzzleService;
import com.puzzleverse.service.PuzzleSolveService;
import com.puzzleverse.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Serves the puzzle library browser, daily challenge shortcut, and puzzle solve arena.
 */
@Controller
public class PuzzleController {

    public static final String SESSION_START_PREFIX = "PUZZLE_START_";

    private final PuzzleService puzzleService;
    private final PuzzleSolveService solveService;
    private final DashboardService dashboardService;
    private final UserService userService;

    public PuzzleController(PuzzleService puzzleService,
                            PuzzleSolveService solveService,
                            DashboardService dashboardService,
                            UserService userService) {
        this.puzzleService = puzzleService;
        this.solveService = solveService;
        this.dashboardService = dashboardService;
        this.userService = userService;
    }

    @GetMapping("/puzzles")
    public String listPuzzles(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Difficulty difficulty,
                              @RequestParam(required = false) Long categoryId,
                              Authentication authentication,
                              Model model) {
        List<Puzzle> puzzles = puzzleService.searchPuzzles(keyword, difficulty, categoryId);
        Set<Long> solvedIds = Collections.emptySet();
        if (authentication != null && authentication.isAuthenticated()) {
            solvedIds = new HashSet<>(dashboardService.getSolvedPuzzleIds(authentication.getName()));
        }

        model.addAttribute("puzzles", puzzles);
        model.addAttribute("categories", puzzleService.getAllCategories());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("solvedIds", solvedIds);
        model.addAttribute("selectedKeyword", keyword != null ? keyword : "");
        model.addAttribute("selectedDifficulty", difficulty);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("dailyPuzzle", puzzleService.getDailyPuzzle());
        return "puzzles";
    }

    @GetMapping("/puzzles/{id}")
    public String solvePuzzlePage(@PathVariable Long id,
                                  Authentication authentication,
                                  HttpSession session,
                                  Model model) {
        Puzzle puzzle = puzzleService.getPuzzleById(id);

        boolean alreadySolved = false;
        if (authentication != null && authentication.isAuthenticated()) {
            User user = userService.getByUsername(authentication.getName());
            alreadySolved = solveService.hasUserSolvedPuzzle(user.getId(), id);

            String attemptToken = UUID.randomUUID().toString();
            session.setAttribute(SESSION_START_PREFIX + id + "_" + attemptToken, System.currentTimeMillis());
            model.addAttribute("attemptToken", attemptToken);
        }

        model.addAttribute("puzzle", puzzle);
        model.addAttribute("alreadySolved", alreadySolved);
        return "puzzle-solve";
    }

    @GetMapping("/daily-challenge")
    public String dailyChallenge() {
        Puzzle daily = puzzleService.getDailyPuzzle();
        return "redirect:/puzzles/" + daily.getId();
    }
}
