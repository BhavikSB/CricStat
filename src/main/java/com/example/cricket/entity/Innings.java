package com.example.cricket.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "innings",
       uniqueConstraints = @UniqueConstraint(columnNames = {"match_id", "innings_number"}))
public class Innings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Column(name = "innings_number", nullable = false)
    private Integer inningsNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "batting_team_id", nullable = false)
    private Team battingTeam;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "bowling_team_id", nullable = false)
    private Team bowlingTeam;

    @Column(name = "total_runs", nullable = false)
    private Integer totalRuns = 0;

    @Column(nullable = false)
    private Integer wickets = 0;

    @Column(name = "overs_played", precision = 5, scale = 1)
    private BigDecimal oversPlayed = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer extras = 0;

    @Column(name = "is_completed", nullable = false)
    private Boolean isCompleted = false;

    @OneToMany(mappedBy = "innings", cascade = CascadeType.ALL,
               fetch = FetchType.LAZY, orphanRemoval = true)
    private List<BallByBallRecord> balls = new ArrayList<>();

    public Innings() {}

    public Innings(Long id, Match match, Integer inningsNumber, Team battingTeam, Team bowlingTeam, Integer totalRuns, Integer wickets, BigDecimal oversPlayed, Integer extras, Boolean isCompleted, List<BallByBallRecord> balls) {
        this.id = id;
        this.match = match;
        this.inningsNumber = inningsNumber;
        this.battingTeam = battingTeam;
        this.bowlingTeam = bowlingTeam;
        this.totalRuns = totalRuns != null ? totalRuns : 0;
        this.wickets = wickets != null ? wickets : 0;
        this.oversPlayed = oversPlayed != null ? oversPlayed : BigDecimal.ZERO;
        this.extras = extras != null ? extras : 0;
        this.isCompleted = isCompleted != null ? isCompleted : false;
        this.balls = balls != null ? balls : new ArrayList<>();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Match getMatch() { return match; }
    public void setMatch(Match match) { this.match = match; }
    public Integer getInningsNumber() { return inningsNumber; }
    public void setInningsNumber(Integer inningsNumber) { this.inningsNumber = inningsNumber; }
    public Team getBattingTeam() { return battingTeam; }
    public void setBattingTeam(Team battingTeam) { this.battingTeam = battingTeam; }
    public Team getBowlingTeam() { return bowlingTeam; }
    public void setBowlingTeam(Team bowlingTeam) { this.bowlingTeam = bowlingTeam; }
    public Integer getTotalRuns() { return totalRuns; }
    public void setTotalRuns(Integer totalRuns) { this.totalRuns = totalRuns; }
    public Integer getWickets() { return wickets; }
    public void setWickets(Integer wickets) { this.wickets = wickets; }
    public BigDecimal getOversPlayed() { return oversPlayed; }
    public void setOversPlayed(BigDecimal oversPlayed) { this.oversPlayed = oversPlayed; }
    public Integer getExtras() { return extras; }
    public void setExtras(Integer extras) { this.extras = extras; }
    public Boolean getIsCompleted() { return isCompleted; }
    public void setIsCompleted(Boolean isCompleted) { this.isCompleted = isCompleted; }
    public List<BallByBallRecord> getBalls() { return balls; }
    public void setBalls(List<BallByBallRecord> balls) { this.balls = balls; }

    public String getScoreDisplay() {
        return totalRuns + "/" + wickets;
    }

    public String getOversDisplay() {
        return oversPlayed.toPlainString();
    }

    public static InningsBuilder builder() { return new InningsBuilder(); }

    public static class InningsBuilder {
        private Long id;
        private Match match;
        private Integer inningsNumber;
        private Team battingTeam;
        private Team bowlingTeam;
        private Integer totalRuns = 0;
        private Integer wickets = 0;
        private BigDecimal oversPlayed = BigDecimal.ZERO;
        private Integer extras = 0;
        private Boolean isCompleted = false;
        private List<BallByBallRecord> balls = new ArrayList<>();

        public InningsBuilder id(Long id) { this.id = id; return this; }
        public InningsBuilder match(Match match) { this.match = match; return this; }
        public InningsBuilder inningsNumber(Integer inningsNumber) { this.inningsNumber = inningsNumber; return this; }
        public InningsBuilder battingTeam(Team battingTeam) { this.battingTeam = battingTeam; return this; }
        public InningsBuilder bowlingTeam(Team bowlingTeam) { this.bowlingTeam = bowlingTeam; return this; }
        public InningsBuilder totalRuns(Integer totalRuns) { this.totalRuns = totalRuns; return this; }
        public InningsBuilder wickets(Integer wickets) { this.wickets = wickets; return this; }
        public InningsBuilder oversPlayed(BigDecimal oversPlayed) { this.oversPlayed = oversPlayed; return this; }
        public InningsBuilder extras(Integer extras) { this.extras = extras; return this; }
        public InningsBuilder isCompleted(Boolean isCompleted) { this.isCompleted = isCompleted; return this; }
        public InningsBuilder balls(List<BallByBallRecord> balls) { this.balls = balls; return this; }

        public Innings build() {
            return new Innings(id, match, inningsNumber, battingTeam, bowlingTeam, totalRuns, wickets, oversPlayed, extras, isCompleted, balls);
        }
    }
}