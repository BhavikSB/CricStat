package com.example.cricket.controller;

import com.example.cricket.entity.Innings;
import com.example.cricket.entity.Match;
import com.example.cricket.service.MatchService;
import com.example.cricket.service.PlayerService;
import com.example.cricket.repository.InningsRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/scorer")
public class ScorerController {

    private final MatchService      matchService;
    private final PlayerService     playerService;
    private final InningsRepository inningsRepository;

    public ScorerController(MatchService matchService, 
                            PlayerService playerService, 
                            InningsRepository inningsRepository) {
        this.matchService = matchService;
        this.playerService = playerService;
        this.inningsRepository = inningsRepository;
    }

    @GetMapping("/{matchId}")
    public String liveScorerPage(@PathVariable Long matchId, Model model) {
        Match match = matchService.getMatchById(matchId);

        if (match.getMatchStatus() == Match.MatchStatus.COMPLETED) {
            return "redirect:/matches/" + matchId + "/summary";
        }

        List<Innings> inningsList = matchService.getInningsForMatch(matchId);
        Innings currentInnings    = inningsList.isEmpty() ? null
                : inningsList.stream()
                             .filter(i -> !Boolean.TRUE.equals(i.getIsCompleted()))
                             .findFirst()
                             .orElse(inningsList.get(inningsList.size() - 1));

        // Players for batting/bowling team dropdowns
        List<?> batsmen = currentInnings != null
                ? playerService.getPlayersByTeam(currentInnings.getBattingTeam().getId())
                : List.of();
        List<?> bowlers = currentInnings != null
                ? playerService.getPlayersByTeam(currentInnings.getBowlingTeam().getId())
                : List.of();

        model.addAttribute("match",          match);
        model.addAttribute("currentInnings", currentInnings);
        model.addAttribute("inningsList",    inningsList);
        model.addAttribute("batsmen",        batsmen);
        model.addAttribute("bowlers",        bowlers);
        model.addAttribute("activePage",     "scorer");
        return "admin/live-scorer";
    }
}