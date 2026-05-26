package com.example.cricket.controller;

import com.example.cricket.entity.BallByBallRecord.ExtraType;
import com.example.cricket.entity.BallByBallRecord.WicketType;
import com.example.cricket.service.ScoringService;
import com.example.cricket.service.ScoringService.ScoringResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for all live scoring AJAX calls.
 * Every scoring button on the live-scorer.html page
 * sends a POST to /api/scoring/ball.
 */
@RestController
@RequestMapping("/api/scoring")
public class ScoringApiController {

    // Standard Logger to replace @Slf4j
    private static final Logger log = LoggerFactory.getLogger(ScoringApiController.class);

    private final ScoringService scoringService;

    // Explicit constructor added here
    public ScoringApiController(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    // ----------------------------------------------------------------
    // POST /api/scoring/ball
    // Called on every button click: 0,1,2,3,4,6,Out,Extra
    // ----------------------------------------------------------------
    @PostMapping("/ball")
    public ResponseEntity<ScoringResult> recordBall(
            @RequestBody BallRequest req) {
        try {
            ScoringResult result = scoringService.processBall(
                    req.inningsId(),
                    req.batsmanId(),
                    req.bowlerId(),
                    req.runsScored(),
                    req.extraRuns() != null ? req.extraRuns() : 0,
                    Boolean.TRUE.equals(req.isWicket()),
                    req.extraType(),
                    req.wicketType(),
                    req.dismissedPlayerId()
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error processing ball: {}", e.getMessage(), e);
            ScoringResult err = ScoringResult.builder()
                    .success(false)
                    .message(e.getMessage())
                    .build();
            return ResponseEntity.badRequest().body(err);
        }
    }

    // ----------------------------------------------------------------
    // GET /api/scoring/innings/{inningsId}/state
    // Poll current state (for reconnect / page refresh)
    // ----------------------------------------------------------------
    @GetMapping("/innings/{inningsId}/state")
    public ResponseEntity<?> getInningsState(@PathVariable Long inningsId) {
        try {
            var recentBalls = scoringService.getRecentBalls(inningsId, 6)
                    .stream()
                    .map(b -> Map.of(
                            "symbol",     b.getDisplaySymbol(),
                            "runs",       b.getRunsScored(),
                            "isWicket",   b.getIsWicket(),
                            "extraType",  b.getExtraType() != null ? b.getExtraType().name() : ""
                    ))
                    .toList();
            return ResponseEntity.ok(Map.of(
                    "recentBalls", recentBalls,
                    "success",     true
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ----------------------------------------------------------------
    // POST /api/scoring/undo  (bonus: undo last ball)
    // ----------------------------------------------------------------
    @PostMapping("/undo")
    public ResponseEntity<?> undoBall(@RequestBody Map<String, Long> body) {
        // Simplified: just return a message — full undo requires reversing DB state
        return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "Undo is not supported in this version."
        ));
    }

    // ----------------------------------------------------------------
    // Request body record
    // ----------------------------------------------------------------
    public record BallRequest(
            Long inningsId,
            Long batsmanId,
            Long bowlerId,
            Integer runsScored,
            Integer extraRuns,
            Boolean isWicket,
            ExtraType extraType,
            WicketType wicketType,
            Long dismissedPlayerId
    ) {}
}