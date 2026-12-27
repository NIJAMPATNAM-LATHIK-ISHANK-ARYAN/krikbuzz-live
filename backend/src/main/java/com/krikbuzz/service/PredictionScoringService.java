package com.krikbuzz.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Prediction;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.PredictionRepository;

@Service
public class PredictionScoringService {

    private final BallRepository ballRepository;
    private final PredictionRepository predictionRepository;

    public PredictionScoringService(
            BallRepository ballRepository,
            PredictionRepository predictionRepository) {
        this.ballRepository = ballRepository;
        this.predictionRepository = predictionRepository;
    }

    @Transactional
    public void scoreCompletedOver(
            Long matchId,
            Integer innings,
            Integer overNumber) {

        List<Ball> balls = ballRepository
            .findByMatch_IdOrderBySeqAsc(matchId)
            .stream()
            .filter(ball ->
                ball.getInnings().equals(innings)
                && ball.getOverNumber().equals(overNumber)
            )
            .toList();

        int totalRuns = balls.stream()
            .mapToInt(ball ->
                (ball.getRuns() == null ? 0 : ball.getRuns())
                + (ball.getExtras() == null ? 0 : ball.getExtras())
            )
            .sum();

        int actualBucket = getBucket(totalRuns);

        List<Prediction> predictions =
            predictionRepository.findByMatch_IdAndInningsAndOverNumber(
                matchId, innings, overNumber
            );

        for (Prediction prediction : predictions) {

            int difference = Math.abs(
                prediction.getBucket() - actualBucket
            );

            int points = difference == 0 ? 10
                       : difference == 1 ? 3
                       : 0;

            prediction.setPoints(points);
            prediction.setScored(true);
        }

        predictionRepository.saveAll(predictions);
    }

    private int getBucket(int runs) {
        if (runs <= 5) return 0;
        if (runs <= 10) return 1;
        return 2;
    }
}
