package com.example.cricket.service;

import com.example.cricket.entity.Player;
import com.example.cricket.entity.Player.PlayerType;
import com.example.cricket.entity.Team;
import com.example.cricket.repository.PlayerRepository;
import com.example.cricket.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final TeamRepository   teamRepository;

    // Explicit constructor added here
    public PlayerService(PlayerRepository playerRepository, TeamRepository teamRepository) {
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
    }

    public List<Player> getAllPlayers() {
        return playerRepository.findAllWithTeamOrderByRuns();
    }

    public List<Player> searchPlayers(String query) {
        return query == null || query.isBlank()
                ? getAllPlayers()
                : playerRepository.searchByName(query);
    }

    public Player getPlayerById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + id));
    }

    public List<Player> getPlayersByTeam(Long teamId) {
        return playerRepository.findByTeamId(teamId);
    }

    @Transactional
    public Player savePlayer(String name, Long teamId, PlayerType type,
                             Integer jerseyNumber) {
        Team team = teamId != null
                ? teamRepository.findById(teamId).orElse(null)
                : null;

        Player player = Player.builder()
                .name(name)
                .team(team)
                .playerType(type)
                .jerseyNumber(jerseyNumber)
                .build();
        return playerRepository.save(player);
    }

    @Transactional
    public Player updatePlayer(Long id, String name, Long teamId,
                               PlayerType type, Integer jerseyNumber) {
        Player player = getPlayerById(id);
        player.setName(name);
        player.setPlayerType(type);
        player.setJerseyNumber(jerseyNumber);

        Team team = teamId != null
                ? teamRepository.findById(teamId).orElse(null)
                : null;
        player.setTeam(team);
        return playerRepository.save(player);
    }

    @Transactional
    public void deletePlayer(Long id) {
        playerRepository.deleteById(id);
    }

    public List<Team> getAllTeams() {
        return teamRepository.findAllByOrderByTeamNameAsc();
    }
}