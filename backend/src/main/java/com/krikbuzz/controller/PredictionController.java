package com.krikbuzz.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.service.PredictionService;

@RestController
@RequestMapping("/api/matches/{matchId}/predictions")
@CrossOrigin(origins = "*")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping
    public ResponseEntity<?> createPrediction(
            @PathVariable Long matchId,
            @RequestBody PredictionRequest request,
            Authentication authentication) {

        try {
            Map<String, Object> result =
                predictionService.createPrediction(
                    authentication.getName(),
                    matchId,
                    request.innings(),
                    request.over(),
                    request.bucket()
                );

            return ResponseEntity.status(HttpStatus.CREATED).body(result);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    public record PredictionRequest(
        Integer innings,
        Integer over,
        Integer bucket
    ) {}
}