package com.krikbuzz.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.krikbuzz.entity.Prediction;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    boolean existsByUser_IdAndMatch_IdAndInningsAndOverNumber(
        Long userId, Long matchId, Integer innings, Integer overNumber
    );

    List<Prediction> findByUser_IdOrderByCreatedAtDesc(Long userId);

    List<Prediction> findByMatch_IdAndInningsAndOverNumber(
        Long matchId, Integer innings, Integer overNumber
    );

    Optional<Prediction> findByUser_IdAndMatch_IdAndInningsAndOverNumber(
        Long userId, Long matchId, Integer innings, Integer overNumber
    );

    @Query("""
        SELECT p.user.id, p.user.username, COALESCE(SUM(p.points), 0)
        FROM Prediction p
        WHERE p.match.id = :matchId
        GROUP BY p.user.id, p.user.username
        ORDER BY SUM(p.points) DESC
    """)
    List<Object[]> findLeaderboardByMatch(Long matchId);
}