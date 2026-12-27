
package com.krikbuzz.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;

@RestController
@RequestMapping("/api/matches/{matchId}/balls")
@CrossOrigin(origins = "*")
public class BallController {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;

    public BallController(
            BallRepository ballRepository,
            MatchRepository matchRepository) {
        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
    }

    @GetMapping
    public List<Ball> getBalls(
            @PathVariable Long matchId,
            @RequestParam(defaultValue = "0") Long since) {

        if (!matchRepository.existsById(matchId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Match not found");
        }

        return ballRepository
                .findByMatch_IdAndSeqGreaterThanOrderBySeqAsc(
                        matchId, since);
    }
}
