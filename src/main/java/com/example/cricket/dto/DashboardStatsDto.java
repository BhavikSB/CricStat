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
// Dashboard Stats DTO
// ============================================================
@Data @NoArgsConstructor @AllArgsConstructor @Builder
class DashboardStatsDto {
    private long totalMatches;
    private long liveMatches;
    private long completedMatches;
    private long upcomingMatches;
    private long totalTeams;
    private long totalPlayers;
    private List<MatchSummaryDto> recentMatches;
    private List<MatchSummaryDto> liveMatchList;
}
