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
// Player DTO
// ============================================================
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class PlayerDto {
    private Long id;

    @NotBlank(message = "Player name is required")
    @Size(max = 100)
    private String name;

    private Long teamId;
    private String teamName;

    @NotNull(message = "Player type is required")
    private PlayerType playerType;

    @Min(0) @Max(999)
    private Integer jerseyNumber;

    private Integer matchesPlayed;
    private Integer totalRuns;
    private Integer totalWickets;
    private Integer highestScore;
    private String bestBowling;
}

