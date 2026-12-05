package com.puzzleverse.controller;

import com.puzzleverse.dto.LeaderboardEntryDto;
import com.puzzleverse.service.LeaderboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * Serves the Global Leaderboard view and JSON standings endpoint.
 */
@Controller
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/leaderboard")
    public String leaderboardPage(Model model) {
        List<LeaderboardEntryDto> entries = leaderboardService.getGlobalLeaderboard();
        model.addAttribute("entries", entries);
        return "leaderboard";
    }

    @GetMapping("/api/leaderboard")
    @ResponseBody
    public List<LeaderboardEntryDto> leaderboardJson() {
        return leaderboardService.getGlobalLeaderboard();
    }
}
