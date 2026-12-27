package com.krikbuzz.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.PredictionRepository;

@Service
public class LeaderboardService {

    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;

    public LeaderboardService(
            PredictionRepository predictionRepository,
            MatchRepository matchRepository) {
        this.predictionRepository = predictionRepository;
        this.matchRepository = matchRepository;
    }

    public List<Map<String, Object>> getLeaderboard(Long matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Match not found"
            );
        }

        List<Object[]> results =
                predictionRepository.findLeaderboardByMatch(matchId);

        List<Map<String, Object>> leaderboard = new ArrayList<>();

        int rank = 1;

        for (Object[] result : results) {
            Map<String, Object> entry = new LinkedHashMap<>();

            entry.put("rank", rank++);
            entry.put("userId", result[0]);
            entry.put("username", result[1]);
            entry.put("points", result[2]);

            leaderboard.add(entry);
        }

        return leaderboard;
    }
}