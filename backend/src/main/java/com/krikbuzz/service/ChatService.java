
package com.krikbuzz.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.entity.Match;
import com.krikbuzz.entity.User;
import com.krikbuzz.repository.ChatRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.UserRepository;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final ChatModerationService chatModerationService;

    private final Map<Long, Deque<Long>> messageTimestamps =
            new ConcurrentHashMap<>();

    public ChatService(
            ChatRepository chatRepository,
            UserRepository userRepository,
            MatchRepository matchRepository,
            ChatModerationService chatModerationService) {

        this.chatRepository = chatRepository;
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
        this.chatModerationService = chatModerationService;
    }

    @Transactional
    public Map<String, Object> sendMessage(
            String email, Long matchId, String message) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"
                ));

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"
                ));

        if (message == null || message.isBlank() || message.length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Message must contain 1 to 500 characters"
            );
        }

        chatModerationService.validateMessage(message);

        long now = System.currentTimeMillis();

        Deque<Long> timestamps = messageTimestamps.computeIfAbsent(
                user.getId(), id -> new ArrayDeque<>()
        );

        synchronized (timestamps) {
            while (!timestamps.isEmpty()
                    && now - timestamps.peekFirst() >= 10_000) {
                timestamps.removeFirst();
            }

            if (timestamps.size() >= 5) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Maximum 5 messages allowed every 10 seconds"
                );
            }

            timestamps.addLast(now);
        }

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setMatch(match);
        chatMessage.setUser(user);
        chatMessage.setMessage(message.trim());

        ChatMessage saved = chatRepository.save(chatMessage);

        return Map.of(
                "id", saved.getId(),
                "username", user.getUsername(),
                "message", saved.getMessage(),
                "createdAt", saved.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMessages(Long matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Match not found"
            );
        }

        return chatRepository
                .findTop50ByMatch_IdOrderByCreatedAtDesc(matchId)
                .stream()
                .map(chat -> Map.<String, Object>of(
                        "id", chat.getId(),
                        "username", chat.getUser().getUsername(),
                        "message", chat.getMessage(),
                        "createdAt", chat.getCreatedAt()
                ))
                .toList();
    }
}
