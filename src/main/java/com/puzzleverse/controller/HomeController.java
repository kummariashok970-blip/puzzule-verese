package com.puzzleverse.controller;

import com.puzzleverse.dto.RegisterRequest;
import com.puzzleverse.exception.DuplicateResourceException;
import com.puzzleverse.service.LeaderboardService;
import com.puzzleverse.service.PuzzleService;
import com.puzzleverse.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles landing page, login, and player registration views.
 */
@Controller
public class HomeController {

    private final PuzzleService puzzleService;
    private final UserService userService;
    private final LeaderboardService leaderboardService;

    public HomeController(PuzzleService puzzleService,
                          UserService userService,
                          LeaderboardService leaderboardService) {
        this.puzzleService = puzzleService;
        this.userService = userService;
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", puzzleService.getAllCategories());
        model.addAttribute("dailyPuzzle", puzzleService.getDailyPuzzle());
        model.addAttribute("topPlayers", leaderboardService.getTopPlayers(3));
        model.addAttribute("totalPuzzles", puzzleService.countActivePuzzles());
        model.addAttribute("totalPlayers", userService.countPlayers());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/dashboard";
        }
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerPlayer(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account created successfully! Sign in to start solving puzzles.");
            return "redirect:/login";
        } catch (DuplicateResourceException | IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }
}
