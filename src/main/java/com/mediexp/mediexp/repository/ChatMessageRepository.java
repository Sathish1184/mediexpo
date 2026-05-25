package com.mediexp.mediexp.repository;

import com.mediexp.mediexp.domain.AppUser;
import com.mediexp.mediexp.domain.ChatMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findTop12ByUserOrderByCreatedAtDesc(AppUser user);

    List<ChatMessage> findTop20ByUserOrderByCreatedAtDesc(AppUser user);

    long countByUser(AppUser user);

    void deleteByUser(AppUser user);
}
