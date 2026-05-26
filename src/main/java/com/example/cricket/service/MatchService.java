package com.example.cricket.service;

import com.example.cricket.entity.*;
import com.example.cricket.entity.Match.MatchStatus;
import com.example.cricket.entity.Match.TossDecision;
import com.example.cricket.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MatchService {

    // Standard Logger to replace @Slf4j
    private static final Logger log = LoggerFactory.getLogger(MatchService.class);

    private final MatchRepository   matchRepository;
    private final TeamRepository    teamRepository;
    private final InningsRepository inningsRepository;
    private final ScoringService    scoringService;

    // Explicit constructor added here
    public MatchService(MatchRepository matchRepository, 
                        TeamRepository teamRepository, 
                        InningsRepository inningsRepository, 
                        ScoringService scoringService) {
        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
        this.inningsRepository = inningsRepository;
        this.scoringService = scoringService;
    }

    // ----------------------------------------------------------------
    // Create / Setup a Match
    // ----------------------------------------------------------------
    @Transactional
    public Match createMatch(Long team1Id, Long team2Id, Long tossWinnerId,
                             TossDecision tossDecision, int totalOvers,
                             String venue, LocalDate matchDate) {
        if (team1Id.equals(team2Id)) {
            throw new IllegalArgumentException("Team 1 and Team 2 cannot be the same.");
        }
        Team team1      = getTeam(team1Id);
        Team team2      = getTeam(team2Id);
        Team tossWinner = getTeam(tossWinnerId);

        Match match = Match.builder()
                .team1(team1)
                .team2(team2)
                .tossWinner(tossWinner)
                .tossDecision(tossDecision)
                .totalOvers(totalOvers)
                .venue(venue)
                .matchDate(matchDate)
                .matchStatus(MatchStatus.UPCOMING)
                .build();
        return matchRepository.save(match);
    }

    // ----------------------------------------------------------------
    // Start Match (transition UPCOMING → LIVE, create innings 1)
    // ----------------------------------------------------------------
    @Transactional
    public Match startMatch(Long matchId) {
        return scoringService.initiateMatch(matchId);
    }

    // ----------------------------------------------------------------
    // Get Live Matches
    // ----------------------------------------------------------------
    public List<Match> getLiveMatches() {
        return matchRepository.findByStatusWithTeams(MatchStatus.LIVE);
    }

    // ----------------------------------------------------------------
    // Get All Matches with teams
    // ----------------------------------------------------------------
    public List<Match> getAllMatches() {
        return matchRepository.findAllWithTeams();
    }

    // ----------------------------------------------------------------
    // Get Completed Matches
    // ----------------------------------------------------------------
    public List<Match> getCompletedMatches() {
        return matchRepository.findByStatusWithTeams(MatchStatus.COMPLETED);
    }

    // ----------------------------------------------------------------
    // Get match by ID
    // ----------------------------------------------------------------
    public Match getMatchById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + id));
    }

    // ----------------------------------------------------------------
    // Get Innings for a match
    // ----------------------------------------------------------------
    public List<Innings> getInningsForMatch(Long matchId) {
        return inningsRepository.findByMatchIdWithTeams(matchId);
    }

    // ----------------------------------------------------------------
    // Dashboard Stats
    // ----------------------------------------------------------------
    public DashboardStats getDashboardStats() {
        return DashboardStats.builder()
                .totalMatches(matchRepository.count())
                .liveMatches(matchRepository.countByMatchStatus(MatchStatus.LIVE))
                .completedMatches(matchRepository.countByMatchStatus(MatchStatus.COMPLETED))
                .upcomingMatches(matchRepository.countByMatchStatus(MatchStatus.UPCOMING))
                .build();
    }

    private Team getTeam(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Team not found: " + id));
    }

    // Standard Java DashboardStats (Lombok Removed)
    public static class DashboardStats {
        private long totalMatches;
        private long liveMatches;
        private long completedMatches;
        private long upcomingMatches;

        public DashboardStats() {}

        public DashboardStats(long totalMatches, long liveMatches, long completedMatches, long upcomingMatches) {
            this.totalMatches = totalMatches;
            this.liveMatches = liveMatches;
            this.completedMatches = completedMatches;
            this.upcomingMatches = upcomingMatches;
        }

        public long getTotalMatches() { return totalMatches; }
        public void setTotalMatches(long totalMatches) { this.totalMatches = totalMatches; }
        public long getLiveMatches() { return liveMatches; }
        public void setLiveMatches(long liveMatches) { this.liveMatches = liveMatches; }
        public long getCompletedMatches() { return completedMatches; }
        public void setCompletedMatches(long completedMatches) { this.completedMatches = completedMatches; }
        public long getUpcomingMatches() { return upcomingMatches; }
        public void setUpcomingMatches(long upcomingMatches) { this.upcomingMatches = upcomingMatches; }

        public static DashboardStatsBuilder builder() { return new DashboardStatsBuilder(); }

        public static class DashboardStatsBuilder {
            private long totalMatches;
            private long liveMatches;
            private long completedMatches;
            private long upcomingMatches;

            public DashboardStatsBuilder totalMatches(long totalMatches) { this.totalMatches = totalMatches; return this; }
            public DashboardStatsBuilder liveMatches(long liveMatches) { this.liveMatches = liveMatches; return this; }
            public DashboardStatsBuilder completedMatches(long completedMatches) { this.completedMatches = completedMatches; return this; }
            public DashboardStatsBuilder upcomingMatches(long upcomingMatches) { this.upcomingMatches = upcomingMatches; return this; }
            public DashboardStats build() {
                return new DashboardStats(totalMatches, liveMatches, completedMatches, upcomingMatches);
            }
        }
    }
}