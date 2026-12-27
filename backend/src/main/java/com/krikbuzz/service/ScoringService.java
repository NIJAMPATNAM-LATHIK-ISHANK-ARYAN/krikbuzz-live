
package com.krikbuzz.service;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.websocket.BallWebSocketHandler;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ScoringService {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final BallWebSocketHandler webSocketHandler;
    private final PredictionScoringService predictionScoringService;
    private final GeminiService geminiService;

    public ScoringService(
            BallRepository ballRepository,
            MatchRepository matchRepository,
            BallWebSocketHandler webSocketHandler,
            PredictionScoringService predictionScoringService,
            GeminiService geminiService) {

        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
        this.webSocketHandler = webSocketHandler;
        this.predictionScoringService = predictionScoringService;
        this.geminiService = geminiService;
    }

    @Transactional
    public Ball addDelivery(
            Long matchId,
            int batRuns,
            int extras,
            String extraType,
            boolean wicket) {

        if (batRuns < 0 || extras < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Runs cannot be negative"
            );
        }

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"
                ));

        String type = extraType == null
                ? ""
                : extraType.trim().toUpperCase();

        boolean legalBall =
                !type.equals("WIDE") && !type.equals("NO_BALL");

        List<Ball> previousBalls =
                ballRepository.findByMatch_IdOrderBySeqAsc(matchId);

        long seq = previousBalls.isEmpty()
                ? 1
                : previousBalls.get(previousBalls.size() - 1).getSeq() + 1;

        int innings = match.getCurrentInnings();

        long legalBallsBefore = previousBalls.stream()
                .filter(b -> b.getInnings().equals(innings))
                .filter(b -> {
                    String t = b.getExtraType();
                    return t == null ||
                            (!t.equalsIgnoreCase("WIDE") &&
                             !t.equalsIgnoreCase("NO_BALL"));
                })
                .count();

        Ball ball = new Ball();
        ball.setMatch(match);
        ball.setSeq(seq);
        ball.setInnings(innings);
        ball.setOverNumber((int) (legalBallsBefore / 6));
        ball.setBallNumber((int) (legalBallsBefore % 6) + 1);
        ball.setRuns(batRuns);
        ball.setExtras(extras);
        ball.setExtraType(type.isEmpty() ? null : type);
        ball.setWicketType(wicket ? "OUT" : null);

        match.setCurrentScore(match.getCurrentScore() + batRuns + extras);

        if (wicket) {
            match.setCurrentWickets(match.getCurrentWickets() + 1);
        }

        long legalBallsAfter =
                legalBallsBefore + (legalBall ? 1 : 0);

        match.setCurrentOver((int) (legalBallsAfter / 6));

        matchRepository.save(match);

        Ball savedBall = ballRepository.save(ball);

        try {
            String prompt = """
                    You are a professional cricket commentator.
                    Write one short commentary sentence under 25 words.
                    Do not invent player names or statistics.

                    Match: %s vs %s
                    Runs: %d
                    Extras: %d
                    Wicket: %s
                    """.formatted(
                    match.getTeamA(),
                    match.getTeamB(),
                    batRuns,
                    extras,
                    wicket ? "Yes" : "No"
            );

            String commentary = geminiService.generateText(prompt);

            if (!commentary.isBlank()) {
                savedBall.setCommentary(commentary);
                savedBall = ballRepository.save(savedBall);
            }
        } catch (Exception e) {
            savedBall.setCommentary("Live delivery update");
        }

        if (legalBall && legalBallsAfter % 6 == 0) {
            predictionScoringService.scoreCompletedOver(
                    matchId, innings, (int) (legalBallsBefore / 6)
            );
        }

        webSocketHandler.broadcast(savedBall);

        return savedBall;
    }
}
