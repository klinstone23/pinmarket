package com.pinmarket.repository;

import com.pinmarket.domain.MessageAttachment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageAttachmentRepository
    extends JpaRepository<MessageAttachment, String> {

    List<MessageAttachment> findByMessage_IdOrderByCreatedAtAsc(
        String messageId
    );

    @Modifying
    @Query(value = """
        UPDATE message_attachments
        SET recipient_viewed_at = CURRENT_TIMESTAMP(6)
        WHERE id = :id
          AND view_once = TRUE
          AND recipient_viewed_at IS NULL
        """, nativeQuery = true)
    int consumeViewOnce(@Param("id") String id);
}
