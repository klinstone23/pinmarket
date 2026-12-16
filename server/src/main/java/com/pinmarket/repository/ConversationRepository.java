package com.pinmarket.repository;

import com.pinmarket.domain.Conversation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ConversationRepository
        extends JpaRepository<Conversation, String> {

    Optional<Conversation> findByParticipantA_IdAndParticipantB_Id(
        String a, String b
    );

    @Query("""
        select c from Conversation c
        join fetch c.participantA
        join fetch c.participantB
        where c.participantA.id = :userId
           or c.participantB.id = :userId
        order by c.updatedAt desc
        """)
    List<Conversation> findAllForUser(@Param("userId") String userId);

    @Query("""
        select c from Conversation c
        join fetch c.participantA
        join fetch c.participantB
        where c.id = :id
          and (c.participantA.id = :userId
               or c.participantB.id = :userId)
        """)
    Optional<Conversation> findForParticipant(
        @Param("id") String id,
        @Param("userId") String userId
    );
}
