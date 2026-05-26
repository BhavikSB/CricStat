package com.example.cricket.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "players")
public class Player {

    public enum PlayerType { BATSMAN, BOWLER, ALL_ROUNDER, WICKETKEEPER }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(name = "player_type", nullable = false, length = 30)
    private PlayerType playerType;

    @Column(name = "jersey_number")
    private Integer jerseyNumber;

    @Column(name = "matches_played")
    private Integer matchesPlayed = 0;

    @Column(name = "total_runs")
    private Integer totalRuns = 0;

    @Column(name = "total_wickets")
    private Integer totalWickets = 0;

    @Column(name = "highest_score")
    private Integer highestScore = 0;

    @Column(name = "best_bowling", length = 10)
    private String bestBowling;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Player() {}

    public Player(Long id, String name, Team team, PlayerType playerType, Integer jerseyNumber, Integer matchesPlayed, Integer totalRuns, Integer totalWickets, Integer highestScore, String bestBowling, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.team = team;
        this.playerType = playerType;
        this.jerseyNumber = jerseyNumber;
        this.matchesPlayed = matchesPlayed != null ? matchesPlayed : 0;
        this.totalRuns = totalRuns != null ? totalRuns : 0;
        this.totalWickets = totalWickets != null ? totalWickets : 0;
        this.highestScore = highestScore != null ? highestScore : 0;
        this.bestBowling = bestBowling;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public PlayerType getPlayerType() { return playerType; }
    public void setPlayerType(PlayerType playerType) { this.playerType = playerType; }
    public Integer getJerseyNumber() { return jerseyNumber; }
    public void setJerseyNumber(Integer jerseyNumber) { this.jerseyNumber = jerseyNumber; }
    public Integer getMatchesPlayed() { return matchesPlayed; }
    public void setMatchesPlayed(Integer matchesPlayed) { this.matchesPlayed = matchesPlayed; }
    public Integer getTotalRuns() { return totalRuns; }
    public void setTotalRuns(Integer totalRuns) { this.totalRuns = totalRuns; }
    public Integer getTotalWickets() { return totalWickets; }
    public void setTotalWickets(Integer totalWickets) { this.totalWickets = totalWickets; }
    public Integer getHighestScore() { return highestScore; }
    public void setHighestScore(Integer highestScore) { this.highestScore = highestScore; }
    public String getBestBowling() { return bestBowling; }
    public void setBestBowling(String bestBowling) { this.bestBowling = bestBowling; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static PlayerBuilder builder() { return new PlayerBuilder(); }

    public static class PlayerBuilder {
        private Long id;
        private String name;
        private Team team;
        private PlayerType playerType;
        private Integer jerseyNumber;
        private Integer matchesPlayed = 0;
        private Integer totalRuns = 0;
        private Integer totalWickets = 0;
        private Integer highestScore = 0;
        private String bestBowling;
        private LocalDateTime createdAt = LocalDateTime.now();

        public PlayerBuilder id(Long id) { this.id = id; return this; }
        public PlayerBuilder name(String name) { this.name = name; return this; }
        public PlayerBuilder team(Team team) { this.team = team; return this; }
        public PlayerBuilder playerType(PlayerType playerType) { this.playerType = playerType; return this; }
        public PlayerBuilder jerseyNumber(Integer jerseyNumber) { this.jerseyNumber = jerseyNumber; return this; }
        public PlayerBuilder matchesPlayed(Integer matchesPlayed) { this.matchesPlayed = matchesPlayed; return this; }
        public PlayerBuilder totalRuns(Integer totalRuns) { this.totalRuns = totalRuns; return this; }
        public PlayerBuilder totalWickets(Integer totalWickets) { this.totalWickets = totalWickets; return this; }
        public PlayerBuilder highestScore(Integer highestScore) { this.highestScore = highestScore; return this; }
        public PlayerBuilder bestBowling(String bestBowling) { this.bestBowling = bestBowling; return this; }
        public PlayerBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Player build() {
            return new Player(id, name, team, playerType, jerseyNumber, matchesPlayed, totalRuns, totalWickets, highestScore, bestBowling, createdAt);
        }
    }
}