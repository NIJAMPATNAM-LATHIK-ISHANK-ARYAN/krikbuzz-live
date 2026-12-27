
package com.krikbuzz.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.krikbuzz.entity.Ball;

@Repository
public interface BallRepository extends JpaRepository<Ball, Long> {

    List<Ball> findByMatch_IdOrderBySeqAsc(Long matchId);

    List<Ball> findByMatch_IdAndSeqGreaterThanOrderBySeqAsc(
            Long matchId, Long seq);

    Optional<Ball> findTopByMatch_IdOrderBySeqDesc(Long matchId);
}
