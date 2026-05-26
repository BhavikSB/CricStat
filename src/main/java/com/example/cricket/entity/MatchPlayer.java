package com.example.cricket.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "match_players")
public class MatchPlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(name = "batting_order")
    private Integer battingOrder;

    @Column(name = "is_playing_xi", nullable = false)
    private Boolean isPlayingXi = true;

    public MatchPlayer() {}

    public MatchPlayer(Long id, Match match, Player player, Team team, Integer battingOrder, Boolean isPlayingXi) {
        this.id = id;
        this.match = match;
        this.player = player;
        this.team = team;
        this.battingOrder = battingOrder;
        this.isPlayingXi = isPlayingXi != null ? isPlayingXi : true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Match getMatch() { return match; }
    public void setMatch(Match match) { this.match = match; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public Integer getBattingOrder() { return battingOrder; }
    public void setBattingOrder(Integer battingOrder) { this.battingOrder = battingOrder; }
    public Boolean getIsPlayingXi() { return isPlayingXi; }
    public void setIsPlayingXi(Boolean isPlayingXi) { this.isPlayingXi = isPlayingXi; }

    public static MatchPlayerBuilder builder() { return new MatchPlayerBuilder(); }

    public static class MatchPlayerBuilder {
        private Long id;
        private Match match;
        private Player player;
        private Team team;
        private Integer battingOrder;
        private Boolean isPlayingXi = true;

        public MatchPlayerBuilder id(Long id) { this.id = id; return this; }
        public MatchPlayerBuilder match(Match match) { this.match = match; return this; }
        public MatchPlayerBuilder player(Player player) { this.player = player; return this; }
        public MatchPlayerBuilder team(Team team) { this.team = team; return this; }
        public MatchPlayerBuilder battingOrder(Integer battingOrder) { this.battingOrder = battingOrder; return this; }
        public MatchPlayerBuilder isPlayingXi(Boolean isPlayingXi) { this.isPlayingXi = isPlayingXi; return this; }

        public MatchPlayer build() {
            return new MatchPlayer(id, match, player, team, battingOrder, isPlayingXi);
        }
    }
}