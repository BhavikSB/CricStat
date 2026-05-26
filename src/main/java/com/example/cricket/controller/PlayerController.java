package com.example.cricket.controller;

import com.example.cricket.entity.Player;
import com.example.cricket.entity.Player.PlayerType;
import com.example.cricket.service.PlayerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/players")
public class PlayerController {

    private final PlayerService playerService;

    // Explicit constructor added here
    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public String playerList(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("players",    playerService.searchPlayers(q));
        model.addAttribute("teams",      playerService.getAllTeams());
        model.addAttribute("playerTypes", PlayerType.values());
        model.addAttribute("searchQuery", q);
        model.addAttribute("activePage", "players");
        return "admin/players";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("teams",      playerService.getAllTeams());
        model.addAttribute("playerTypes", PlayerType.values());
        model.addAttribute("activePage", "players");
        return "admin/player-form";
    }

    @PostMapping("/save")
    public String savePlayer(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam(required = false) Long teamId,
            @RequestParam PlayerType playerType,
            @RequestParam(required = false) Integer jerseyNumber,
            RedirectAttributes ra) {
        try {
            if (id != null) {
                playerService.updatePlayer(id, name, teamId, playerType, jerseyNumber);
                ra.addFlashAttribute("success", "Player updated successfully.");
            } else {
                playerService.savePlayer(name, teamId, playerType, jerseyNumber);
                ra.addFlashAttribute("success", "Player added successfully.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/players";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("player",     playerService.getPlayerById(id));
        model.addAttribute("teams",      playerService.getAllTeams());
        model.addAttribute("playerTypes", PlayerType.values());
        model.addAttribute("activePage", "players");
        return "admin/player-form";
    }

    @PostMapping("/delete/{id}")
    public String deletePlayer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            playerService.deletePlayer(id);
            ra.addFlashAttribute("success", "Player deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Cannot delete player: " + e.getMessage());
        }
        return "redirect:/players";
    }
}