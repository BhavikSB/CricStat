package com.example.cricket.controller;

import com.example.cricket.entity.Match;
import com.example.cricket.entity.Match.TossDecision;
import com.example.cricket.service.MatchService;
import com.example.cricket.service.PlayerService;
import com.example.cricket.repository.TeamRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/matches")
public class MatchController {

    private final MatchService   matchService;
    private final PlayerService  playerService;
    private final TeamRepository teamRepository;

    // Explicit constructor added here to fix the compilation error
    public MatchController(MatchService matchService, 
                           PlayerService playerService, 
                           TeamRepository teamRepository) {
        this.matchService = matchService;
        this.playerService = playerService;
        this.teamRepository = teamRepository;
    }

    // ---- List / History ----
    @GetMapping
    public String matchList(Model model) {
        model.addAttribute("allMatches",       matchService.getAllMatches());
        model.addAttribute("liveMatches",      matchService.getLiveMatches());
        model.addAttribute("completedMatches", matchService.getCompletedMatches());
        model.addAttribute("activePage",       "matches");
        return "admin/match-history";
    }

    // ---- Setup Form ----
    @GetMapping("/setup")
    public String setupForm(Model model) {
        model.addAttribute("teams",      teamRepository.findAllByOrderByTeamNameAsc());
        model.addAttribute("activePage", "setup");
        return "admin/match-setup";
    }

    // ---- Create Match ----
    @PostMapping("/create")
    public String createMatch(
            @RequestParam Long team1Id,
            @RequestParam Long team2Id,
            @RequestParam Long tossWinnerId,
            @RequestParam TossDecision tossDecision,
            @RequestParam int totalOvers,
            @RequestParam(required = false) String venue,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate matchDate,
            RedirectAttributes ra) {
        try {
            Match match = matchService.createMatch(team1Id, team2Id, tossWinnerId,
                                                   tossDecision, totalOvers, venue, matchDate);
            ra.addFlashAttribute("success", "Match created! Start the match to begin scoring.");
            return "redirect:/matches/" + match.getId() + "/start";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/matches/setup";
        }
    }

    // ---- Start Match → redirect to Live Scorer ----
    @GetMapping("/{id}/start")
    public String startMatch(@PathVariable Long id, RedirectAttributes ra) {
        try {
            matchService.startMatch(id);
            return "redirect:/scorer/" + id;
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/matches";
        }
    }

    // ---- Match Summary ----
    @GetMapping("/{id}/summary")
    public String matchSummary(@PathVariable Long id, Model model) {
        Match match = matchService.getMatchById(id);
        model.addAttribute("match",      match);
        model.addAttribute("inningsList", matchService.getInningsForMatch(id));
        model.addAttribute("activePage", "matches");
        return "admin/match-summary";
    }
}