
package com.krikbuzz.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatusCode;
import java.util.List;
import java.util.Locale;

@Service
public class ChatModerationService {

    private final GeminiService geminiService;

    private final List<String> blockedTerms = List.of(
            "kill yourself",
            "go die",
            "racial slur",
            "threaten you"
    );

    public ChatModerationService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public void validateMessage(String message) {

        if (message == null || message.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Message cannot be empty"
            );
        }

        String normalized = message.toLowerCase(Locale.ROOT);

        boolean blocked = blockedTerms.stream()
                .anyMatch(normalized::contains);

        if (blocked) {
            rejectMessage();
        }

        try {
            String prompt = """
                    You are a moderation classifier for a public cricket fan chat.

                    Classify the following message.

                    BLOCK messages containing targeted harassment,
                    credible threats, hate speech, or severe abuse.

                    ALLOW ordinary cricket discussion, criticism,
                    friendly banter, and harmless jokes.

                    Return exactly one word: ALLOW or BLOCK.

                    MESSAGE:
                    %s
                    """.formatted(message);

            String result = geminiService.generateText(prompt);

            if ("BLOCK".equalsIgnoreCase(result.trim())) {
                rejectMessage();
            }

            if (!"ALLOW".equalsIgnoreCase(result.trim())) {
                throw new IllegalStateException(
                        "Unclear moderation response"
                );
            }

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Chat moderation is temporarily unavailable"
            );
        }
    }

    private void rejectMessage() {
    throw new ResponseStatusException(
            HttpStatusCode.valueOf(422),
            "Message rejected by chat moderation"
    );
}
}
