package com.example.cricket.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ball_by_ball_records")
public class BallByBallRecord {

    public enum ExtraType { WIDE, NO_BALL, BYE, LEG_BYE }
    public enum WicketType {
        BOWLED, CAUGHT, LBW, RUN_OUT, STUMPED,
        HIT_WICKET, OBSTRUCTING_FIELD, HANDLED_BALL
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "innings_id", nullable = false)
    private Innings innings;

    @Column(name = "over_number", nullable = false)
    private Integer overNumber;

    @Column(name = "ball_number", nullable = false)
    private Integer ballNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batsman_id")
    private Player batsman;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bowler_id")
    private Player bowler;

    @Column(name = "runs_scored", nullable = false)
    private Integer runsScored = 0;

    @Column(name = "extra_runs", nullable = false)
    private Integer extraRuns = 0;

    @Column(name = "is_wicket", nullable = false)
    private Boolean isWicket = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "extra_type", length = 15)
    private ExtraType extraType;

    @Enumerated(EnumType.STRING)
    @Column(name = "wicket_type", length = 20)
    private WicketType wicketType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dismissed_player_id")
    private Player dismissedPlayer;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public BallByBallRecord() {}

    public BallByBallRecord(Long id, Innings innings, Integer overNumber, Integer ballNumber, Player batsman, Player bowler, Integer runsScored, Integer extraRuns, Boolean isWicket, ExtraType extraType, WicketType wicketType, Player dismissedPlayer, LocalDateTime createdAt) {
        this.id = id;
        this.innings = innings;
        this.overNumber = overNumber;
        this.ballNumber = ballNumber;
        this.batsman = batsman;
        this.bowler = bowler;
        this.runsScored = runsScored != null ? runsScored : 0;
        this.extraRuns = extraRuns != null ? extraRuns : 0;
        this.isWicket = isWicket != null ? isWicket : false;
        this.extraType = extraType;
        this.wicketType = wicketType;
        this.dismissedPlayer = dismissedPlayer;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Innings getInnings() { return innings; }
    public void setInnings(Innings innings) { this.innings = innings; }
    public Integer getOverNumber() { return overNumber; }
    public void setOverNumber(Integer overNumber) { this.overNumber = overNumber; }
    public Integer getBallNumber() { return ballNumber; }
    public void setBallNumber(Integer ballNumber) { this.ballNumber = ballNumber; }
    public Player getBatsman() { return batsman; }
    public void setBatsman(Player batsman) { this.batsman = batsman; }
    public Player getBowler() { return bowler; }
    public void setBowler(Player bowler) { this.bowler = bowler; }
    public Integer getRunsScored() { return runsScored; }
    public void setRunsScored(Integer runsScored) { this.runsScored = runsScored; }
    public Integer getExtraRuns() { return extraRuns; }
    public void setExtraRuns(Integer extraRuns) { this.extraRuns = extraRuns; }
    public Boolean getIsWicket() { return isWicket; }
    public void setIsWicket(Boolean isWicket) { this.isWicket = isWicket; }
    public ExtraType getExtraType() { return extraType; }
    public void setExtraType(ExtraType extraType) { this.extraType = extraType; }
    public WicketType getWicketType() { return wicketType; }
    public void setWicketType(WicketType wicketType) { this.wicketType = wicketType; }
    public Player getDismissedPlayer() { return dismissedPlayer; }
    public void setDismissedPlayer(Player dismissedPlayer) { this.dismissedPlayer = dismissedPlayer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getDisplaySymbol() {
        if (Boolean.TRUE.equals(isWicket)) return "W";
        if (extraType == ExtraType.WIDE)   return "Wd";
        if (extraType == ExtraType.NO_BALL) return "Nb";
        if (extraType == ExtraType.BYE)    return "B";
        if (extraType == ExtraType.LEG_BYE) return "Lb";
        int total = runsScored + extraRuns;
        return String.valueOf(total);
    }

    public static BallByBallRecordBuilder builder() { return new BallByBallRecordBuilder(); }

    public static class BallByBallRecordBuilder {
        private Long id;
        private Innings innings;
        private Integer overNumber;
        private Integer ballNumber;
        private Player batsman;
        private Player bowler;
        private Integer runsScored = 0;
        private Integer extraRuns = 0;
        private Boolean isWicket = false;
        private ExtraType extraType;
        private WicketType wicketType;
        private Player dismissedPlayer;
        private LocalDateTime createdAt = LocalDateTime.now();

        public BallByBallRecordBuilder id(Long id) { this.id = id; return this; }
        public BallByBallRecordBuilder innings(Innings innings) { this.innings = innings; return this; }
        public BallByBallRecordBuilder overNumber(Integer overNumber) { this.overNumber = overNumber; return this; }
        public BallByBallRecordBuilder ballNumber(Integer ballNumber) { this.ballNumber = ballNumber; return this; }
        public BallByBallRecordBuilder batsman(Player batsman) { this.batsman = batsman; return this; }
        public BallByBallRecordBuilder bowler(Player bowler) { this.bowler = bowler; return this; }
        public BallByBallRecordBuilder runsScored(Integer runsScored) { this.runsScored = runsScored; return this; }
        public BallByBallRecordBuilder extraRuns(Integer extraRuns) { this.extraRuns = extraRuns; return this; }
        public BallByBallRecordBuilder isWicket(Boolean isWicket) { this.isWicket = isWicket; return this; }
        public BallByBallRecordBuilder extraType(ExtraType extraType) { this.extraType = extraType; return this; }
        public BallByBallRecordBuilder wicketType(WicketType wicketType) { this.wicketType = wicketType; return this; }
        public BallByBallRecordBuilder dismissedPlayer(Player dismissedPlayer) { this.dismissedPlayer = dismissedPlayer; return this; }
        public BallByBallRecordBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public BallByBallRecord build() {
            return new BallByBallRecord(id, innings, overNumber, ballNumber, batsman, bowler, runsScored, extraRuns, isWicket, extraType, wicketType, dismissedPlayer, createdAt);
        }
    }
}