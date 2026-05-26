package com.example.cricket.repository;

import com.example.cricket.entity.Innings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InningsRepository extends JpaRepository<Innings, Long> {

    List<Innings> findByMatchIdOrderByInningsNumber(Long matchId);

    Optional<Innings> findByMatchIdAndInningsNumber(Long matchId, Integer inningsNumber);

    @Query("SELECT i FROM Innings i JOIN FETCH i.battingTeam JOIN FETCH i.bowlingTeam " +
           "WHERE i.match.id = :matchId ORDER BY i.inningsNumber")
    List<Innings> findByMatchIdWithTeams(@Param("matchId") Long matchId);
}