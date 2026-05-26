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
// Match Setup DTO
// ============================================================
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class MatchSetupDto {
    @NotNull(message = "Team 1 is required")
    private Long team1Id;

    @NotNull(message = "Team 2 is required")
    private Long team2Id;

    @NotNull(message = "Toss winner is required")
    private Long tossWinnerId;

    @NotNull(message = "Toss decision is required")
    private TossDecision tossDecision;

    @NotNull @Min(1) @Max(50)
    private Integer totalOvers;

    private String venue;
    private LocalDate matchDate;
}