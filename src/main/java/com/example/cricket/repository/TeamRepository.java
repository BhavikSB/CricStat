package com.example.cricket.repository;

import com.example.cricket.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findAllByOrderByTeamNameAsc();
    boolean existsByTeamName(String teamName);
}