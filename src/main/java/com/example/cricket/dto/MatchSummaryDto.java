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
// Match Summary DTO
// ============================================================
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class MatchSummaryDto {
    private Long matchId;
    private String team1Name;
    private String team1Short;
    private String team2Name;
    private String team2Short;
    private String venue;
    private LocalDate matchDate;
    private MatchStatus status;
    private String resultSummary;
    private String innings1Score;
    private String innings2Score;
}