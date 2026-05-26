package com.example.cricket.controller;

import com.example.cricket.entity.Match;
import com.example.cricket.service.MatchService;
import com.example.cricket.service.PlayerService;
import com.example.cricket.repository.TeamRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final MatchService   matchService;
    private final PlayerService  playerService;
    private final TeamRepository teamRepository;

    // Explicit constructor added here to fix the compilation error
    public DashboardController(MatchService matchService, 
                               PlayerService playerService, 
                               TeamRepository teamRepository) {
        this.matchService = matchService;
        this.playerService = playerService;
        this.teamRepository = teamRepository;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        MatchService.DashboardStats stats = matchService.getDashboardStats();
        model.addAttribute("stats",          stats);
        model.addAttribute("liveMatches",    matchService.getLiveMatches());
        model.addAttribute("recentMatches",  matchService.getCompletedMatches()
                                                         .stream().limit(5).toList());
        model.addAttribute("totalTeams",     teamRepository.count());
        model.addAttribute("totalPlayers",   playerService.getAllPlayers().size());
        model.addAttribute("activePage",     "dashboard");
        return "admin/dashboard";
    }
}