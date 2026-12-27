
package com.krikbuzz.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.service.ScoringService;

@RestController
@RequestMapping("/api/matches/{matchId}/deliveries")
@CrossOrigin(origins = "*")
public class DeliveryController {

    private final ScoringService scoringService;

    public DeliveryController(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @PostMapping
    public Ball addDelivery(
            @PathVariable Long matchId,
            @RequestBody DeliveryRequest request) {

        return scoringService.addDelivery(
                matchId,
                request.batRuns(),
                request.extras(),
                request.extraType(),
                request.wicket()
        );
    }

    public record DeliveryRequest(
            int batRuns,
            int extras,
            String extraType,
            boolean wicket
    ) {}
}
