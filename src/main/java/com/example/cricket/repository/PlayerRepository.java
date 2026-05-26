package com.example.cricket.repository;

import com.example.cricket.entity.Player;
import com.example.cricket.entity.Player.PlayerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findByTeamId(Long teamId);

    List<Player> findByTeamIdAndPlayerType(Long teamId, PlayerType playerType);

    @Query("SELECT p FROM Player p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Player> searchByName(@Param("query") String query);

    @Query("SELECT p FROM Player p LEFT JOIN FETCH p.team " +
           "ORDER BY p.totalRuns DESC")
    List<Player> findAllWithTeamOrderByRuns();
}