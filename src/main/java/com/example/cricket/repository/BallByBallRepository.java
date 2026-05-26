package com.example.cricket.repository;

import com.example.cricket.entity.BallByBallRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BallByBallRepository extends JpaRepository<BallByBallRecord, Long> {

    List<BallByBallRecord> findByInningsIdOrderByOverNumberAscBallNumberAsc(Long inningsId);

    @Query("SELECT b FROM BallByBallRecord b WHERE b.innings.id = :inningsId " +
           "ORDER BY b.overNumber DESC, b.ballNumber DESC LIMIT :limit")
    List<BallByBallRecord> findRecentBalls(@Param("inningsId") Long inningsId,
                                            @Param("limit") int limit);

    @Query("SELECT b FROM BallByBallRecord b " +
           "WHERE b.innings.id = :inningsId AND b.overNumber = :overNumber " +
           "ORDER BY b.ballNumber ASC")
    List<BallByBallRecord> findByInningsAndOver(@Param("inningsId") Long inningsId,
                                                @Param("overNumber") Integer overNumber);

    @Query("SELECT COUNT(b) FROM BallByBallRecord b WHERE b.innings.id = :inningsId " +
           "AND b.extraType IS NULL OR b.extraType NOT IN ('WIDE', 'NO_BALL')")
    int countLegalBalls(@Param("inningsId") Long inningsId);
}