package com.pinmarket.repository;

import com.pinmarket.domain.Message;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public interface MessageRepository extends JpaRepository<Message, String> {

    List<Message> findByConversation_IdOrderByCreatedAtAsc(
        String conversationId, Sort sort
    );

    Optional<Message> findTopByConversation_IdOrderByCreatedAtDesc(
        String conversationId
    );

    long countByConversation_IdAndSender_IdNotAndReadAtIsNull(
        String conversationId, String userId
    );

    @Modifying
    @Query("""
        update Message m set m.readAt = :now
        where m.conversation.id = :conversationId
          and m.sender.id <> :userId
          and m.readAt is null
        """)
    int markReceivedMessagesRead(
        @Param("conversationId") String conversationId,
        @Param("userId") String userId,
        @Param("now") Instant now
    );
}
