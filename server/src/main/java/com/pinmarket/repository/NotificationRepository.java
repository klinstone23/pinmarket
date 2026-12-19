package com.pinmarket.repository;

import com.pinmarket.domain.Notification;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    long countByUser_Id(String userId);

    Page<Notification> findByUser_IdOrderByCreatedAtDesc(
        String userId, Pageable pageable
    );

    long countByUser_IdAndReadAtIsNull(String userId);

    boolean existsByIdAndUser_Id(String id, String userId);

    @EntityGraph(attributePaths = {"user"})
    Page<Notification> findByPublicationEvent_IdOrderByCreatedAtAsc(
        String eventId, Pageable pageable
    );

    @Modifying
    @Query("""
        update Notification n
        set n.readAt = :readAt
        where n.id = :id
          and n.user.id = :userId
          and n.readAt is null
        """)
    int markRead(
        @Param("id") String id,
        @Param("userId") String userId,
        @Param("readAt") Instant readAt
    );

    @Modifying
    @Query("""
        update Notification n
        set n.readAt = :readAt
        where n.user.id = :userId
          and n.readAt is null
        """)
    int markAllRead(@Param("userId") String userId, @Param("readAt") Instant readAt);
}
