package com.krikbuzz.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.krikbuzz.entity.Match;
import com.krikbuzz.entity.Prediction;
import com.krikbuzz.entity.User;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.PredictionRepository;
import com.krikbuzz.repository.UserRepository;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final BallRepository ballRepository;

    public PredictionService(
            PredictionRepository predictionRepository,
            UserRepository userRepository,
            MatchRepository matchRepository,
            BallRepository ballRepository) {
        this.predictionRepository = predictionRepository;
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
        this.ballRepository = ballRepository;
    }

    @Transactional
    public Map<String, Object> createPrediction(
            String email,
            Long matchId,
            Integer innings,
            Integer over,
            Integer bucket) {

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new IllegalArgumentException("Match not found"));

        if (innings == null || over == null || bucket == null
                || innings < 1 || over < 0 || bucket < 0 || bucket > 2) {
            throw new IllegalArgumentException("Invalid prediction details");
        }

        if (!innings.equals(match.getCurrentInnings())
                || !over.equals(match.getCurrentOver())) {
            throw new IllegalArgumentException("Prediction is not for the current over");
        }

        boolean overStarted = ballRepository
            .findByMatch_IdOrderBySeqAsc(matchId)
            .stream()
            .anyMatch(ball ->
                ball.getInnings().equals(innings)
                && ball.getOverNumber().equals(over)
            );

        if (overStarted) {
            throw new IllegalArgumentException("Predictions are locked because the over has started");
        }

        if (predictionRepository.existsByUser_IdAndMatch_IdAndInningsAndOverNumber(
                user.getId(), matchId, innings, over)) {
            throw new IllegalArgumentException("You have already predicted for this over");
        }

        Prediction prediction = new Prediction();
        prediction.setUser(user);
        prediction.setMatch(match);
        prediction.setInnings(innings);
        prediction.setOverNumber(over);
        prediction.setBucket(bucket);

        predictionRepository.save(prediction);

        return Map.of(
            "message", "Prediction submitted successfully",
            "bucket", bucket,
            "points", 0
        );
    }
}