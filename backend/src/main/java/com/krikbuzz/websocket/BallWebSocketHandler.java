
package com.krikbuzz.websocket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;

import tools.jackson.databind.ObjectMapper;

@Component
public class BallWebSocketHandler extends TextWebSocketHandler {

    private final BallRepository ballRepository;
    private final ObjectMapper objectMapper;

    private final Map<Long, CopyOnWriteArraySet<WebSocketSession>> sessions =
            new ConcurrentHashMap<>();

    public BallWebSocketHandler(
            BallRepository ballRepository,
            ObjectMapper objectMapper) {

        this.ballRepository = ballRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        Map<String, String> params = getParams(session);

        Long matchId = Long.parseLong(params.get("matchId"));
        Long since = Long.parseLong(params.getOrDefault("since", "0"));

        sessions.computeIfAbsent(
                matchId,
                id -> new CopyOnWriteArraySet<>()
        ).add(session);

        var missedBalls = ballRepository
                .findByMatch_IdAndSeqGreaterThanOrderBySeqAsc(matchId, since);

        for (Ball ball : missedBalls) {
            session.sendMessage(new TextMessage(
                    objectMapper.writeValueAsString(toMessage(ball))
            ));
        }
    }

    public void broadcast(Ball ball) {

        Long matchId = ball.getMatch().getId();

        var matchSessions = sessions.get(matchId);

        if (matchSessions == null) {
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(toMessage(ball));

            for (WebSocketSession session : matchSessions) {
                if (session.isOpen()) {
                    synchronized (session) {
                        session.sendMessage(new TextMessage(json));
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {

        sessions.values().forEach(set -> set.remove(session));
    }

    private Map<String, Object> toMessage(Ball ball) {

        Map<String, Object> message = new ConcurrentHashMap<>();

        message.put("type", "ball");
        message.put("seq", ball.getSeq());
        message.put("innings", ball.getInnings());
        message.put("overNumber", ball.getOverNumber());
        message.put("ballNumber", ball.getBallNumber());
        message.put("runs", ball.getRuns());
        message.put("extras", ball.getExtras());
        message.put(
                "wicketType",
                ball.getWicketType() == null ? "" : ball.getWicketType()
        );

        return message;
    }

    private Map<String, String> getParams(WebSocketSession session) {

        Map<String, String> params = new ConcurrentHashMap<>();

        String query = session.getUri().getQuery();

        if (query != null) {
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);

                if (parts.length == 2) {
                    params.put(parts[0], parts[1]);
                }
            }
        }
        return params;
    }
}
