package com.example.cricket.dto;

import com.example.cricket.entity.BallByBallRecord.ExtraType;
import com.example.cricket.entity.BallByBallRecord.WicketType;
import com.example.cricket.entity.Match.MatchStatus;
import com.example.cricket.entity.Match.TossDecision;
import com.example.cricket.entity.Player.PlayerType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;



// ============================================================
// Scoring Response DTO (returned after each ball)
// ============================================================
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class ScoringResponseDto {
    private Long inningsId;
    private Integer totalRuns;
    private Integer wickets;
    private String oversDisplay;      // e.g. "14.3"
    private String scoreDisplay;      // e.g. "145/3"
    private Double runRate;
    private List<String> recentBalls; // last 6 symbols
    private Boolean inningsComplete;
    private Boolean matchComplete;
    private String resultSummary;
    private String message;
    private Boolean success;

    // Target info (2nd innings)
    private Integer target;
    private Integer runsRequired;
    private Integer ballsRemaining;
}

