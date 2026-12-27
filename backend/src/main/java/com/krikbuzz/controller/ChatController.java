package com.krikbuzz.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.service.ChatService;

@RestController
@RequestMapping("/api/matches/{matchId}/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public List<Map<String, Object>> getMessages(
            @PathVariable Long matchId) {
        return chatService.getMessages(matchId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> sendMessage(
            @PathVariable Long matchId,
            @RequestBody ChatRequest request,
            Authentication authentication) {

        return chatService.sendMessage(
                authentication.getName(),
                matchId,
                request.message()
        );
    }

    public record ChatRequest(String message) {}
}