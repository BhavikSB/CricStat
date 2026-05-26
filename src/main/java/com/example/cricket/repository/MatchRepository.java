package com.example.cricket.repository;

import com.example.cricket.entity.Match;
import com.example.cricket.entity.Match.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByMatchStatusOrderByMatchDateDesc(MatchStatus status);

    @Query("SELECT m FROM Match m JOIN FETCH m.team1 JOIN FETCH m.team2 " +
           "ORDER BY m.matchDate DESC")
    List<Match> findAllWithTeams();

    @Query("SELECT m FROM Match m JOIN FETCH m.team1 JOIN FETCH m.team2 " +
           "WHERE m.matchStatus = :status ORDER BY m.matchDate DESC")
    List<Match> findByStatusWithTeams(MatchStatus status);

    long countByMatchStatus(MatchStatus status);
}