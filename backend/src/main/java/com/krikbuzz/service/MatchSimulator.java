package com.krikbuzz.service;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.krikbuzz.entity.Match;
import com.krikbuzz.repository.MatchRepository;

@Component
public class MatchSimulator {

    private final ScoringService scoringService;
    private final MatchRepository matchRepository;

    public MatchSimulator(ScoringService scoringService,
                          MatchRepository matchRepository) {
        this.scoringService = scoringService;
        this.matchRepository = matchRepository;
    }

    @Scheduled(fixedRate = 3000)
    public void simulateDelivery() {

        long matchId = 1L;

        Match match = matchRepository.findById(matchId).orElse(null);

        // Stop if there is no match, the team is all out, or 20 overs are done
        if (match == null
                || match.getCurrentWickets() >= 10
                || match.getCurrentOver() >= 20) {
            return;
        }

        int[] possibleRuns = {0, 0, 1, 1, 2, 3, 4, 6};

        int runs = possibleRuns[
            ThreadLocalRandom.current().nextInt(possibleRuns.length)
        ];

        boolean wicket =
            ThreadLocalRandom.current().nextInt(100) < 5;

        scoringService.addDelivery(matchId, runs, 0, null, wicket);

        System.out.println(
            "SIMULATED DELIVERY: " + runs + " runs | Wicket: " + wicket
        );
    }
}