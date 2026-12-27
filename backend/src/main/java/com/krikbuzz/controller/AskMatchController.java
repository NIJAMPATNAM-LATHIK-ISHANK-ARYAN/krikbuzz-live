
package com.krikbuzz.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.service.AskMatchService;

@RestController
@RequestMapping("/api/matches/{matchId}/ask")
@CrossOrigin(origins = "*")
public class AskMatchController {

    private final AskMatchService askMatchService;

    public AskMatchController(AskMatchService askMatchService) {
        this.askMatchService = askMatchService;
    }

    @PostMapping
public Map<String, String> askQuestion(
        @PathVariable Long matchId,
        @RequestBody AskRequest request,
        Authentication authentication) {

    System.out.println("ASK MATCH CONTROLLER REACHED");

    try {
        return askMatchService.askQuestion(
                matchId,
                request.question()
        );
    } catch (Exception e) {
        System.err.println("ASK MATCH ERROR:");
        e.printStackTrace();
        throw e;
    }
}

    public record AskRequest(String question) {}
}
