package com.puzzleverse.controller;

import com.puzzleverse.dto.PuzzleFormRequest;
import com.puzzleverse.entity.Difficulty;
import com.puzzleverse.entity.Puzzle;
import com.puzzleverse.service.LeaderboardService;
import com.puzzleverse.service.PuzzleService;
import com.puzzleverse.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Provides full administrative management of puzzles, users, and player performance.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final PuzzleService puzzleService;
    private final UserService userService;
    private final LeaderboardService leaderboardService;

    public AdminController(PuzzleService puzzleService,
                           UserService userService,
                           LeaderboardService leaderboardService) {
        this.puzzleService = puzzleService;
        this.userService = userService;
        this.leaderboardService = leaderboardService;
    }

    @GetMapping
    public String adminDashboard(Model model) {
        model.addAttribute("puzzles", puzzleService.getAllPuzzlesForAdmin());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("leaderboard", leaderboardService.getGlobalLeaderboard());
        model.addAttribute("totalPuzzles", puzzleService.countActivePuzzles());
        model.addAttribute("totalPlayers", userService.countPlayers());
        return "admin/dashboard";
    }

    @GetMapping("/puzzles/new")
    public String newPuzzleForm(Model model) {
        model.addAttribute("puzzleForm", new PuzzleFormRequest());
        model.addAttribute("categories", puzzleService.getAllCategories());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("isEdit", false);
        return "admin/puzzle-form";
    }

    @PostMapping("/puzzles/new")
    public String createPuzzle(@Valid @ModelAttribute("puzzleForm") PuzzleFormRequest form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", puzzleService.getAllCategories());
            model.addAttribute("difficulties", Difficulty.values());
            model.addAttribute("isEdit", false);
            return "admin/puzzle-form";
        }
        puzzleService.createPuzzle(form);
        redirectAttributes.addFlashAttribute("successMessage", "New puzzle created successfully!");
        return "redirect:/admin";
    }

    @GetMapping("/puzzles/{id}/edit")
    public String editPuzzleForm(@PathVariable Long id, Model model) {
        Puzzle puzzle = puzzleService.getPuzzleById(id);
        model.addAttribute("puzzleForm", puzzleService.toFormRequest(puzzle));
        model.addAttribute("categories", puzzleService.getAllCategories());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("isEdit", true);
        return "admin/puzzle-form";
    }

    @PostMapping("/puzzles/{id}/edit")
    public String updatePuzzle(@PathVariable Long id,
                               @Valid @ModelAttribute("puzzleForm") PuzzleFormRequest form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", puzzleService.getAllCategories());
            model.addAttribute("difficulties", Difficulty.values());
            model.addAttribute("isEdit", true);
            return "admin/puzzle-form";
        }
        puzzleService.updatePuzzle(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Puzzle updated successfully!");
        return "redirect:/admin";
    }

    @PostMapping("/puzzles/{id}/delete")
    public String deletePuzzle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        puzzleService.deletePuzzle(id);
        redirectAttributes.addFlashAttribute("successMessage", "Puzzle deleted.");
        return "redirect:/admin";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUserStatus(@PathVariable Long id,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "User account status updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin";
    }
}
