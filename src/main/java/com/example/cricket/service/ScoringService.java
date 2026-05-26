package com.example.cricket.service;

import com.example.cricket.entity.*;
import com.example.cricket.entity.BallByBallRecord.ExtraType;
import com.example.cricket.entity.Match.MatchStatus;
import com.example.cricket.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Service
public class ScoringService {

    // Standard Logger to replace @Slf4j
    private static final Logger log = LoggerFactory.getLogger(ScoringService.class);

    private final MatchRepository       matchRepository;
    private final InningsRepository     inningsRepository;
    private final BallByBallRepository  ballRepository;
    private final PlayerRepository      playerRepository;

    // Explicit constructor added here
    public ScoringService(MatchRepository matchRepository, 
                          InningsRepository inningsRepository, 
                          BallByBallRepository ballRepository, 
                          PlayerRepository playerRepository) {
        this.matchRepository = matchRepository;
        this.inningsRepository = inningsRepository;
        this.ballRepository = ballRepository;
        this.playerRepository = playerRepository;
    }

    // ----------------------------------------------------------------
    // 1. MATCH INITIATION
    // ----------------------------------------------------------------
    @Transactional
    public Match initiateMatch(Long matchId) {
        Match match = getMatch(matchId);
        if (match.getMatchStatus() != MatchStatus.UPCOMING) {
            throw new IllegalStateException("Match already started or completed.");
        }

        // Determine batting team for innings 1 based on toss
        Team battingTeam;
        Team bowlingTeam;
        if (match.getTossDecision() == Match.TossDecision.BAT) {
            battingTeam = match.getTossWinner();
            bowlingTeam = battingTeam.equals(match.getTeam1()) ? match.getTeam2() : match.getTeam1();
        } else {
            bowlingTeam  = match.getTossWinner();
            battingTeam  = bowlingTeam.equals(match.getTeam1()) ? match.getTeam2() : match.getTeam1();
        }

        Innings innings1 = Innings.builder()
                .match(match)
                .inningsNumber(1)
                .battingTeam(battingTeam)
                .bowlingTeam(bowlingTeam)
                .build();
        inningsRepository.save(innings1);

        match.setMatchStatus(MatchStatus.LIVE);
        return matchRepository.save(match);
    }

    // ----------------------------------------------------------------
    // 2. PROCESS A BALL (core scoring engine)
    // ----------------------------------------------------------------
    @Transactional
    public ScoringResult processBall(Long inningsId,
                                     Long batsmanId, Long bowlerId,
                                     int runsScored, int extraRuns,
                                     boolean isWicket, ExtraType extraType,
                                     BallByBallRecord.WicketType wicketType,
                                     Long dismissedPlayerId) {

        Innings innings = getInnings(inningsId);
        if (Boolean.TRUE.equals(innings.getIsCompleted())) {
            throw new IllegalStateException("Innings is already complete.");
        }

        Player batsman  = playerRepository.findById(batsmanId)
                .orElseThrow(() -> new IllegalArgumentException("Batsman not found"));
        Player bowler   = playerRepository.findById(bowlerId)
                .orElseThrow(() -> new IllegalArgumentException("Bowler not found"));
        Player dismissed = dismissedPlayerId != null
                ? playerRepository.findById(dismissedPlayerId).orElse(null) : null;

        // --- Compute current over/ball position ---
        boolean isLegalBall = (extraType == null
                || (extraType != ExtraType.WIDE && extraType != ExtraType.NO_BALL));
        int[] pos = computeNextBallPosition(innings, isLegalBall);
        int overNumber = pos[0];
        int ballNumber = pos[1];

        // --- Persist Ball Record ---
        BallByBallRecord ball = BallByBallRecord.builder()
                .innings(innings)
                .overNumber(overNumber)
                .ballNumber(ballNumber)
                .batsman(batsman)
                .bowler(bowler)
                .runsScored(runsScored)
                .extraRuns(extraRuns)
                .isWicket(isWicket)
                .extraType(extraType)
                .wicketType(wicketType)
                .dismissedPlayer(dismissed)
                .build();
        ballRepository.save(ball);

        // --- Update Innings Summary ---
        innings.setTotalRuns(innings.getTotalRuns() + runsScored + extraRuns);
        if (isWicket) {
            innings.setWickets(innings.getWickets() + 1);
        }
        if (extraType == ExtraType.WIDE || extraType == ExtraType.BYE
                || extraType == ExtraType.LEG_BYE || extraType == ExtraType.NO_BALL) {
            innings.setExtras(innings.getExtras() + extraRuns);
        }
        if (isLegalBall) {
            innings.setOversPlayed(computeOversPlayed(innings));
        }

        // --- Update Player Stats ---
        batsman.setTotalRuns(batsman.getTotalRuns() + runsScored);
        if (runsScored > batsman.getHighestScore()) {
            batsman.setHighestScore(runsScored);
        }
        playerRepository.save(batsman);

        if (isWicket && dismissed == null) {
            // bowler gets credit
            bowler.setTotalWickets(bowler.getTotalWickets() + 1);
            playerRepository.save(bowler);
        }

        // --- Check innings completion ---
        boolean inningsOver = checkInningsCompletion(innings);
        innings.setIsCompleted(inningsOver);
        inningsRepository.save(innings);

        // --- Check match result (2nd innings) ---
        ScoringResult result = buildScoringResult(innings, ball);
        if (inningsOver) {
            result = handleInningsComplete(innings, result);
        }

        return result;
    }

    // ----------------------------------------------------------------
    // 3. INNINGS SWITCH
    // ----------------------------------------------------------------
    @Transactional
    public Innings switchInnings(Long matchId) {
        List<Innings> allInnings = inningsRepository.findByMatchIdOrderByInningsNumber(matchId);
        if (allInnings.size() >= 2) {
            throw new IllegalStateException("Match already has 2 innings.");
        }

        Innings first = allInnings.get(0);
        first.setIsCompleted(true);
        inningsRepository.save(first);

        Match match = getMatch(matchId);
        Innings innings2 = Innings.builder()
                .match(match)
                .inningsNumber(2)
                .battingTeam(first.getBowlingTeam())
                .bowlingTeam(first.getBattingTeam())
                .build();
        return inningsRepository.save(innings2);
    }

    // ----------------------------------------------------------------
    // 4. MATCH RESULT CALCULATION
    // ----------------------------------------------------------------
    @Transactional
    public String calculateResult(Long matchId) {
        List<Innings> inningsList = inningsRepository.findByMatchIdWithTeams(matchId);
        if (inningsList.size() < 2) return "Match in progress";

        Innings first  = inningsList.get(0);
        Innings second = inningsList.get(1);
        Match   match  = getMatch(matchId);

        int target = first.getTotalRuns() + 1;
        String result;

        if (second.getTotalRuns() >= target) {
            int wicketsLeft = 10 - second.getWickets();
            result = second.getBattingTeam().getTeamName()
                    + " won by " + wicketsLeft + " wicket(s)";
            match.setWinnerTeam(second.getBattingTeam());
        } else if (Boolean.TRUE.equals(second.getIsCompleted())) {
            int diff = first.getTotalRuns() - second.getTotalRuns();
            result = first.getBattingTeam().getTeamName()
                    + " won by " + diff + " run(s)";
            match.setWinnerTeam(first.getBattingTeam());
        } else {
            return "Match in progress";
        }

        match.setResultSummary(result);
        match.setMatchStatus(MatchStatus.COMPLETED);
        matchRepository.save(match);
        return result;
    }

    // ----------------------------------------------------------------
    // 5. RECENT BALLS (for timeline UI)
    // ----------------------------------------------------------------
    public List<BallByBallRecord> getRecentBalls(Long inningsId, int count) {
        return ballRepository.findRecentBalls(inningsId, count);
    }

    // ----------------------------------------------------------------
    // PRIVATE HELPERS
    // ----------------------------------------------------------------

    private int[] computeNextBallPosition(Innings innings, boolean isLegal) {
        List<BallByBallRecord> existing =
                ballRepository.findByInningsIdOrderByOverNumberAscBallNumberAsc(innings.getId());

        int legalCount = (int) existing.stream()
                .filter(b -> b.getExtraType() == null
                        || (b.getExtraType() != ExtraType.WIDE
                        && b.getExtraType() != ExtraType.NO_BALL))
                .count();

        int overNumber = (legalCount / 6) + 1;
        int ballInOver = (legalCount % 6) + 1;

        if (!isLegal) {
            // Wide/NoBall: same ball number, attach to current over
            ballInOver = Math.max(ballInOver, 1);
        }
        return new int[]{overNumber, ballInOver};
    }

    private BigDecimal computeOversPlayed(Innings innings) {
        List<BallByBallRecord> all =
                ballRepository.findByInningsIdOrderByOverNumberAscBallNumberAsc(innings.getId());

        long legal = all.stream()
                .filter(b -> b.getExtraType() == null
                        || (b.getExtraType() != ExtraType.WIDE
                        && b.getExtraType() != ExtraType.NO_BALL))
                .count();

        long completedOvers = legal / 6;
        long ballsInCurrentOver = legal % 6;

        return new BigDecimal(completedOvers + "." + ballsInCurrentOver);
    }

    private boolean checkInningsCompletion(Innings innings) {
        Match match = innings.getMatch();
        
        // 1. Are they all out?
        if (innings.getWickets() >= 10) return true;

        // 2. Are the overs finished?
        BigDecimal overs = computeOversPlayed(innings);
        if (overs.compareTo(new BigDecimal(match.getTotalOvers())) >= 0) return true;

        // 3. NEW: Did they successfully chase down the target in the 2nd Innings?
        if (innings.getInningsNumber() == 2) {
            List<Innings> allInnings = inningsRepository.findByMatchIdOrderByInningsNumber(match.getId());
            if (!allInnings.isEmpty()) {
                int target = allInnings.get(0).getTotalRuns() + 1;
                if (innings.getTotalRuns() >= target) {
                    return true; // Match over! Target reached!
                }
            }
        }

        return false;
    }

    private ScoringResult handleInningsComplete(Innings innings, ScoringResult result) {
        Match match = innings.getMatch();
        List<Innings> all = inningsRepository.findByMatchIdOrderByInningsNumber(match.getId());

        result.setInningsComplete(true);

        if (innings.getInningsNumber() == 1) {
            // Auto-create innings 2
            Innings innings2 = Innings.builder()
                    .match(match)
                    .inningsNumber(2)
                    .battingTeam(innings.getBowlingTeam())
                    .bowlingTeam(innings.getBattingTeam())
                    .build();
            inningsRepository.save(innings2);
            result.setNextInningsId(innings2.getId());
            result.setMessage("Innings 1 complete! " + innings.getScoreDisplay()
                    + " — Switch to innings 2. Target: " + (innings.getTotalRuns() + 1));
        } else {
            // End of match
            String matchResult = calculateResult(match.getId());
            result.setMatchComplete(true);
            result.setResultSummary(matchResult);
            result.setMessage("Match Complete: " + matchResult);
        }
        return result;
    }

    private ScoringResult buildScoringResult(Innings innings, BallByBallRecord lastBall) {
        List<BallByBallRecord> recent = ballRepository.findRecentBalls(innings.getId(), 6);
        List<String> symbols = recent.stream()
                .map(BallByBallRecord::getDisplaySymbol)
                .toList();

        BigDecimal overs = computeOversPlayed(innings);
        double runRate = overs.doubleValue() > 0
                ? innings.getTotalRuns() / overs.doubleValue()
                : 0.0;

        // Build over-by-over map
        Map<Integer, List<BallByBallRecord>> overMap = new LinkedHashMap<>();
        List<BallByBallRecord> allBalls = ballRepository
                .findByInningsIdOrderByOverNumberAscBallNumberAsc(innings.getId());
        for (BallByBallRecord b : allBalls) {
            overMap.computeIfAbsent(b.getOverNumber(), k -> new java.util.ArrayList<>()).add(b);
        }

        return ScoringResult.builder()
                .inningsId(innings.getId())
                .totalRuns(innings.getTotalRuns())
                .wickets(innings.getWickets())
                .oversDisplay(overs.toPlainString())
                .scoreDisplay(innings.getScoreDisplay())
                .runRate(Math.round(runRate * 100.0) / 100.0)
                .recentBalls(symbols)
                .inningsComplete(false)
                .matchComplete(false)
                .success(true)
                .build();
    }

    private Match getMatch(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + id));
    }

    private Innings getInnings(Long id) {
        return inningsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Innings not found: " + id));
    }

    // ----------------------------------------------------------------
    // Standard Java ScoringResult (Lombok Removed)
    // ----------------------------------------------------------------
    public static class ScoringResult {
        private Long inningsId;
        private Long nextInningsId;
        private Integer totalRuns;
        private Integer wickets;
        private String oversDisplay;
        private String scoreDisplay;
        private Double runRate;
        private List<String> recentBalls;
        private Boolean inningsComplete;
        private Boolean matchComplete;
        private String resultSummary;
        private String message;
        private Boolean success;
        private Integer target;
        private Integer runsRequired;
        private Integer ballsRemaining;

        public ScoringResult() {}

        public ScoringResult(Long inningsId, Long nextInningsId, Integer totalRuns, Integer wickets, String oversDisplay, String scoreDisplay, Double runRate, List<String> recentBalls, Boolean inningsComplete, Boolean matchComplete, String resultSummary, String message, Boolean success, Integer target, Integer runsRequired, Integer ballsRemaining) {
            this.inningsId = inningsId;
            this.nextInningsId = nextInningsId;
            this.totalRuns = totalRuns;
            this.wickets = wickets;
            this.oversDisplay = oversDisplay;
            this.scoreDisplay = scoreDisplay;
            this.runRate = runRate;
            this.recentBalls = recentBalls;
            this.inningsComplete = inningsComplete;
            this.matchComplete = matchComplete;
            this.resultSummary = resultSummary;
            this.message = message;
            this.success = success;
            this.target = target;
            this.runsRequired = runsRequired;
            this.ballsRemaining = ballsRemaining;
        }

        public Long getInningsId() { return inningsId; }
        public void setInningsId(Long inningsId) { this.inningsId = inningsId; }
        public Long getNextInningsId() { return nextInningsId; }
        public void setNextInningsId(Long nextInningsId) { this.nextInningsId = nextInningsId; }
        public Integer getTotalRuns() { return totalRuns; }
        public void setTotalRuns(Integer totalRuns) { this.totalRuns = totalRuns; }
        public Integer getWickets() { return wickets; }
        public void setWickets(Integer wickets) { this.wickets = wickets; }
        public String getOversDisplay() { return oversDisplay; }
        public void setOversDisplay(String oversDisplay) { this.oversDisplay = oversDisplay; }
        public String getScoreDisplay() { return scoreDisplay; }
        public void setScoreDisplay(String scoreDisplay) { this.scoreDisplay = scoreDisplay; }
        public Double getRunRate() { return runRate; }
        public void setRunRate(Double runRate) { this.runRate = runRate; }
        public List<String> getRecentBalls() { return recentBalls; }
        public void setRecentBalls(List<String> recentBalls) { this.recentBalls = recentBalls; }
        public Boolean getInningsComplete() { return inningsComplete; }
        public void setInningsComplete(Boolean inningsComplete) { this.inningsComplete = inningsComplete; }
        public Boolean getMatchComplete() { return matchComplete; }
        public void setMatchComplete(Boolean matchComplete) { this.matchComplete = matchComplete; }
        public String getResultSummary() { return resultSummary; }
        public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Boolean getSuccess() { return success; }
        public void setSuccess(Boolean success) { this.success = success; }
        public Integer getTarget() { return target; }
        public void setTarget(Integer target) { this.target = target; }
        public Integer getRunsRequired() { return runsRequired; }
        public void setRunsRequired(Integer runsRequired) { this.runsRequired = runsRequired; }
        public Integer getBallsRemaining() { return ballsRemaining; }
        public void setBallsRemaining(Integer ballsRemaining) { this.ballsRemaining = ballsRemaining; }

        public static ScoringResultBuilder builder() { return new ScoringResultBuilder(); }

        public static class ScoringResultBuilder {
            private Long inningsId;
            private Long nextInningsId;
            private Integer totalRuns;
            private Integer wickets;
            private String oversDisplay;
            private String scoreDisplay;
            private Double runRate;
            private List<String> recentBalls;
            private Boolean inningsComplete;
            private Boolean matchComplete;
            private String resultSummary;
            private String message;
            private Boolean success;
            private Integer target;
            private Integer runsRequired;
            private Integer ballsRemaining;

            public ScoringResultBuilder inningsId(Long inningsId) { this.inningsId = inningsId; return this; }
            public ScoringResultBuilder nextInningsId(Long nextInningsId) { this.nextInningsId = nextInningsId; return this; }
            public ScoringResultBuilder totalRuns(Integer totalRuns) { this.totalRuns = totalRuns; return this; }
            public ScoringResultBuilder wickets(Integer wickets) { this.wickets = wickets; return this; }
            public ScoringResultBuilder oversDisplay(String oversDisplay) { this.oversDisplay = oversDisplay; return this; }
            public ScoringResultBuilder scoreDisplay(String scoreDisplay) { this.scoreDisplay = scoreDisplay; return this; }
            public ScoringResultBuilder runRate(Double runRate) { this.runRate = runRate; return this; }
            public ScoringResultBuilder recentBalls(List<String> recentBalls) { this.recentBalls = recentBalls; return this; }
            public ScoringResultBuilder inningsComplete(Boolean inningsComplete) { this.inningsComplete = inningsComplete; return this; }
            public ScoringResultBuilder matchComplete(Boolean matchComplete) { this.matchComplete = matchComplete; return this; }
            public ScoringResultBuilder resultSummary(String resultSummary) { this.resultSummary = resultSummary; return this; }
            public ScoringResultBuilder message(String message) { this.message = message; return this; }
            public ScoringResultBuilder success(Boolean success) { this.success = success; return this; }
            public ScoringResultBuilder target(Integer target) { this.target = target; return this; }
            public ScoringResultBuilder runsRequired(Integer runsRequired) { this.runsRequired = runsRequired; return this; }
            public ScoringResultBuilder ballsRemaining(Integer ballsRemaining) { this.ballsRemaining = ballsRemaining; return this; }

            public ScoringResult build() {
                return new ScoringResult(inningsId, nextInningsId, totalRuns, wickets, oversDisplay, scoreDisplay, runRate, recentBalls, inningsComplete, matchComplete, resultSummary, message, success, target, runsRequired, ballsRemaining);
            }
        }
    }
}