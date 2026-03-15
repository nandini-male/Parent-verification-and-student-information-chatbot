package com.university.parentportalchatbot.repository;

import com.university.parentportalchatbot.model.ChatSession;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    Optional<ChatSession> findByParentPhone(String parentPhone);
}
