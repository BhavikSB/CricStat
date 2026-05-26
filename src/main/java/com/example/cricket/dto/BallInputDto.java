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
// Ball Input DTO (from AJAX scoring button)
// ============================================================
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class BallInputDto {
    @NotNull private Long inningsId;
    @NotNull private Long batsmanId;
    @NotNull private Long bowlerId;

    @NotNull @Min(0) @Max(6)
    private Integer runsScored;

    @Min(0) @Max(5)
    private Integer extraRuns;

    private Boolean isWicket;
    private ExtraType extraType;
    private WicketType wicketType;
    private Long dismissedPlayerId;
}
