package com.pinmarket.repository;
import com.pinmarket.domain.Notification; import java.util.*; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
public interface NotificationRepository extends JpaRepository<Notification,String>{
 long countByUser_Id(String userId);
 Page<Notification> findByUser_IdOrderByCreatedAtDesc(String userId,Pageable pageable);
 long countByUser_IdAndReadAtIsNull(String userId);
 @EntityGraph(attributePaths={"user"}) org.springframework.data.domain.Page<Notification> findByPublicationEvent_IdOrderByCreatedAtAsc(String eventId,org.springframework.data.domain.Pageable pageable);
 @Modifying @Query("update Notification n set n.readAt=current_timestamp where n.id=:id and n.user.id=:userId and n.readAt is null") int markRead(@Param("id") String id,@Param("userId") String userId);
 @Modifying @Query("update Notification n set n.readAt=current_timestamp where n.user.id=:userId and n.readAt is null") int markAllRead(@Param("userId") String userId);
}
