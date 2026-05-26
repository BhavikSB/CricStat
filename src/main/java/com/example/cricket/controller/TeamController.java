package com.example.cricket.controller;

import com.example.cricket.entity.Team;
import com.example.cricket.repository.TeamRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/teams")
public class TeamController {

    private final TeamRepository teamRepository;

    // Explicit constructor for dependency injection
    public TeamController(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    // ---- List Teams & Search ----
    @GetMapping
    public String teamList(@RequestParam(required = false) String q, Model model) {
        List<Team> teams;
        
        if (q != null && !q.isBlank()) {
            // Memory filter for simple search
            teams = teamRepository.findAllByOrderByTeamNameAsc().stream()
                    .filter(t -> t.getTeamName().toLowerCase().contains(q.toLowerCase()) || 
                                 t.getShortName().toLowerCase().contains(q.toLowerCase()))
                    .toList();
        } else {
            teams = teamRepository.findAllByOrderByTeamNameAsc();
        }

        model.addAttribute("teams", teams);
        model.addAttribute("searchQuery", q);
        model.addAttribute("activePage", "teams");
        return "admin/teams";
    }

    // ---- Show Add Form ----
    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("activePage", "teams");
        return "admin/team-form";
    }

    // ---- Save or Update Team ----
    @PostMapping("/save")
    public String saveTeam(
            @RequestParam(required = false) Long id,
            @RequestParam String teamName,
            @RequestParam String shortName,
            @RequestParam(required = false) String coachName,
            @RequestParam(required = false) String country,
            RedirectAttributes ra) {
        try {
            if (id != null) {
                // Update existing
                Team team = teamRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid team Id:" + id));
                team.setTeamName(teamName);
                team.setShortName(shortName);
                team.setCoachName(coachName);
                team.setCountry(country);
                teamRepository.save(team);
                ra.addFlashAttribute("success", "Team updated successfully.");
            } else {
                // Create new
                Team newTeam = new Team();
                newTeam.setTeamName(teamName);
                newTeam.setShortName(shortName);
                newTeam.setCoachName(coachName);
                newTeam.setCountry(country);
                newTeam.setCreatedAt(LocalDateTime.now());
                teamRepository.save(newTeam);
                ra.addFlashAttribute("success", "Team added successfully.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error saving team: " + e.getMessage());
        }
        return "redirect:/teams";
    }

    // ---- Show Edit Form ----
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Team team = teamRepository.findById(id).orElse(null);
        if (team == null) {
            ra.addFlashAttribute("error", "Team not found.");
            return "redirect:/teams";
        }
        model.addAttribute("team", team);
        model.addAttribute("activePage", "teams");
        return "admin/team-form";
    }

    // ---- Delete Team ----
    @PostMapping("/delete/{id}")
    public String deleteTeam(@PathVariable Long id, RedirectAttributes ra) {
        try {
            teamRepository.deleteById(id);
            ra.addFlashAttribute("success", "Team deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete team (it may have players or matches attached): " + e.getMessage());
        }
        return "redirect:/teams";
    }
}