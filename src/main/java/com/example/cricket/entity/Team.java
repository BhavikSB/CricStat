package com.example.cricket.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "teams")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_name", nullable = false, length = 100)
    private String teamName;

    @Column(name = "short_name", nullable = false, length = 10)
    private String shortName;

    @Column(name = "coach_name", length = 100)
    private String coachName;

    @Column(length = 60)
    private String country;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Player> players = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Team() {}

    public Team(Long id, String teamName, String shortName, String coachName, String country, List<Player> players, LocalDateTime createdAt) {
        this.id = id;
        this.teamName = teamName;
        this.shortName = shortName;
        this.coachName = coachName;
        this.country = country;
        this.players = players != null ? players : new ArrayList<>();
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public String getShortName() { return shortName; }
    public void setShortName(String shortName) { this.shortName = shortName; }
    public String getCoachName() { return coachName; }
    public void setCoachName(String coachName) { this.coachName = coachName; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public List<Player> getPlayers() { return players; }
    public void setPlayers(List<Player> players) { this.players = players; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static TeamBuilder builder() { return new TeamBuilder(); }

    public static class TeamBuilder {
        private Long id;
        private String teamName;
        private String shortName;
        private String coachName;
        private String country;
        private List<Player> players = new ArrayList<>();
        private LocalDateTime createdAt = LocalDateTime.now();

        public TeamBuilder id(Long id) { this.id = id; return this; }
        public TeamBuilder teamName(String teamName) { this.teamName = teamName; return this; }
        public TeamBuilder shortName(String shortName) { this.shortName = shortName; return this; }
        public TeamBuilder coachName(String coachName) { this.coachName = coachName; return this; }
        public TeamBuilder country(String country) { this.country = country; return this; }
        public TeamBuilder players(List<Player> players) { this.players = players; return this; }
        public TeamBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Team build() {
            return new Team(id, teamName, shortName, coachName, country, players, createdAt);
        }
    }
}