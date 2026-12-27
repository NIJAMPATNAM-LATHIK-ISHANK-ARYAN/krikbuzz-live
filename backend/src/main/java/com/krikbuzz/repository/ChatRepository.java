package com.krikbuzz.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.krikbuzz.entity.ChatMessage;

public interface ChatRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findTop50ByMatch_IdOrderByCreatedAtDesc(Long matchId);
}