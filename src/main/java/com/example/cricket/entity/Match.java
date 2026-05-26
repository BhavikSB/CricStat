package com.example.cricket.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "matches")
public class Match {

    public enum MatchStatus { UPCOMING, LIVE, COMPLETED }
    public enum TossDecision { BAT, BOWL }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "team1_id", nullable = false)
    private Team team1;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "team2_id", nullable = false)
    private Team team2;

    @Column(length = 150)
    private String venue;

    @Column(name = "match_date")
    private LocalDate matchDate;

    @Column(name = "total_overs", nullable = false)
    private Integer totalOvers = 20;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "toss_winner_id")
    private Team tossWinner;

    @Enumerated(EnumType.STRING)
    @Column(name = "toss_decision", length = 10)
    private TossDecision tossDecision;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_status", nullable = false, length = 15)
    private MatchStatus matchStatus = MatchStatus.UPCOMING;

    @Column(name = "result_summary", length = 255)
    private String resultSummary;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "winner_team_id")
    private Team winnerTeam;

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Innings> innings = new ArrayList<>();

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MatchPlayer> matchPlayers = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Match() {}

    public Match(Long id, Team team1, Team team2, String venue, LocalDate matchDate, Integer totalOvers, Team tossWinner, TossDecision tossDecision, MatchStatus matchStatus, String resultSummary, Team winnerTeam, List<Innings> innings, List<MatchPlayer> matchPlayers, LocalDateTime createdAt) {
        this.id = id;
        this.team1 = team1;
        this.team2 = team2;
        this.venue = venue;
        this.matchDate = matchDate;
        this.totalOvers = totalOvers != null ? totalOvers : 20;
        this.tossWinner = tossWinner;
        this.tossDecision = tossDecision;
        this.matchStatus = matchStatus != null ? matchStatus : MatchStatus.UPCOMING;
        this.resultSummary = resultSummary;
        this.winnerTeam = winnerTeam;
        this.innings = innings != null ? innings : new ArrayList<>();
        this.matchPlayers = matchPlayers != null ? matchPlayers : new ArrayList<>();
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Team getTeam1() { return team1; }
    public void setTeam1(Team team1) { this.team1 = team1; }
    public Team getTeam2() { return team2; }
    public void setTeam2(Team team2) { this.team2 = team2; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public LocalDate getMatchDate() { return matchDate; }
    public void setMatchDate(LocalDate matchDate) { this.matchDate = matchDate; }
    public Integer getTotalOvers() { return totalOvers; }
    public void setTotalOvers(Integer totalOvers) { this.totalOvers = totalOvers; }
    public Team getTossWinner() { return tossWinner; }
    public void setTossWinner(Team tossWinner) { this.tossWinner = tossWinner; }
    public TossDecision getTossDecision() { return tossDecision; }
    public void setTossDecision(TossDecision tossDecision) { this.tossDecision = tossDecision; }
    public MatchStatus getMatchStatus() { return matchStatus; }
    public void setMatchStatus(MatchStatus matchStatus) { this.matchStatus = matchStatus; }
    public String getResultSummary() { return resultSummary; }
    public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }
    public Team getWinnerTeam() { return winnerTeam; }
    public void setWinnerTeam(Team winnerTeam) { this.winnerTeam = winnerTeam; }
    public List<Innings> getInnings() { return innings; }
    public void setInnings(List<Innings> innings) { this.innings = innings; }
    public List<MatchPlayer> getMatchPlayers() { return matchPlayers; }
    public void setMatchPlayers(List<MatchPlayer> matchPlayers) { this.matchPlayers = matchPlayers; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static MatchBuilder builder() { return new MatchBuilder(); }

    public static class MatchBuilder {
        private Long id;
        private Team team1;
        private Team team2;
        private String venue;
        private LocalDate matchDate;
        private Integer totalOvers = 20;
        private Team tossWinner;
        private TossDecision tossDecision;
        private MatchStatus matchStatus = MatchStatus.UPCOMING;
        private String resultSummary;
        private Team winnerTeam;
        private List<Innings> innings = new ArrayList<>();
        private List<MatchPlayer> matchPlayers = new ArrayList<>();
        private LocalDateTime createdAt = LocalDateTime.now();

        public MatchBuilder id(Long id) { this.id = id; return this; }
        public MatchBuilder team1(Team team1) { this.team1 = team1; return this; }
        public MatchBuilder team2(Team team2) { this.team2 = team2; return this; }
        public MatchBuilder venue(String venue) { this.venue = venue; return this; }
        public MatchBuilder matchDate(LocalDate matchDate) { this.matchDate = matchDate; return this; }
        public MatchBuilder totalOvers(Integer totalOvers) { this.totalOvers = totalOvers; return this; }
        public MatchBuilder tossWinner(Team tossWinner) { this.tossWinner = tossWinner; return this; }
        public MatchBuilder tossDecision(TossDecision tossDecision) { this.tossDecision = tossDecision; return this; }
        public MatchBuilder matchStatus(MatchStatus matchStatus) { this.matchStatus = matchStatus; return this; }
        public MatchBuilder resultSummary(String resultSummary) { this.resultSummary = resultSummary; return this; }
        public MatchBuilder winnerTeam(Team winnerTeam) { this.winnerTeam = winnerTeam; return this; }
        public MatchBuilder innings(List<Innings> innings) { this.innings = innings; return this; }
        public MatchBuilder matchPlayers(List<MatchPlayer> matchPlayers) { this.matchPlayers = matchPlayers; return this; }
        public MatchBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Match build() {
            return new Match(id, team1, team2, venue, matchDate, totalOvers, tossWinner, tossDecision, matchStatus, resultSummary, winnerTeam, innings, matchPlayers, createdAt);
        }
    }
}