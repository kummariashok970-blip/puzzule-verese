package com.puzzleverse.controller;

import com.puzzleverse.dto.DashboardStatsDto;
import com.puzzleverse.dto.ProfileUpdateRequest;
import com.puzzleverse.entity.User;
import com.puzzleverse.exception.DuplicateResourceException;
import com.puzzleverse.service.DashboardService;
import com.puzzleverse.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles the authenticated Player Dashboard, performance stats API, and Profile settings.
 */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserService userService;

    public DashboardController(DashboardService dashboardService, UserService userService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String playerDashboard(Authentication authentication, Model model) {
        String username = authentication.getName();
        model.addAttribute("stats", dashboardService.getPlayerStats(username));
        model.addAttribute("recentAttempts", dashboardService.getRecentActivity(username));
        model.addAttribute("badges", dashboardService.getPlayerBadges(username));
        return "dashboard";
    }

    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public DashboardStatsDto dashboardStatsApi(Authentication authentication) {
        return dashboardService.getPlayerStats(authentication.getName());
    }

    @GetMapping("/profile")
    public String profilePage(Authentication authentication, Model model) {
        User user = userService.getByUsername(authentication.getName());
        if (!model.containsAttribute("profileRequest")) {
            ProfileUpdateRequest req = new ProfileUpdateRequest();
            req.setFullName(user.getFullName());
            req.setEmail(user.getEmail());
            req.setBio(user.getBio());
            req.setAvatarColor(user.getAvatarColor());
            model.addAttribute("profileRequest", req);
        }
        model.addAttribute("stats", dashboardService.getPlayerStats(authentication.getName()));
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileRequest") ProfileUpdateRequest request,
                                BindingResult bindingResult,
                                Authentication authentication,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("stats", dashboardService.getPlayerStats(authentication.getName()));
            return "profile";
        }
        try {
            userService.updateProfile(authentication.getName(), request);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
            return "redirect:/profile";
        } catch (DuplicateResourceException | IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("stats", dashboardService.getPlayerStats(authentication.getName()));
            return "profile";
        }
    }
}
