
package com.careerpilot.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.careerpilot.ai.entity.Conversation;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    List<Conversation> findByUserIdOrderByUpdatedAtDesc(Long userId);

    Optional<Conversation> findByUserIdAndConversationId(
            Long userId,
            String conversationId
    );

    boolean existsByUserIdAndConversationId(
            Long userId,
            String conversationId
    );

    void deleteByUserIdAndConversationId(
            Long userId,
            String conversationId
    );
}
