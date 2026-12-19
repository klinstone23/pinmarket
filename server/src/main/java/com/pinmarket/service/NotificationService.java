package com.pinmarket.service;
import com.pinmarket.domain.Notification;import com.pinmarket.domain.User;import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.repository.NotificationRepository;import jakarta.transaction.Transactional;import java.time.Instant;import java.util.*;import org.springframework.data.domain.PageRequest;import org.springframework.stereotype.Service;
@Service public class NotificationService {
 private final NotificationRepository notifications;private final DtoMapper mapper;public NotificationService(NotificationRepository n,DtoMapper m){notifications=n;mapper=m;}
 @Transactional public NotificationPage list(String userId,int page,int limit){int p=Math.max(1,page),size=Math.min(50,Math.max(1,limit));var rows=notifications.findByUser_IdOrderByCreatedAtDesc(userId,PageRequest.of(p-1,size));return new NotificationPage(rows.getContent().stream().map(mapper::notification).toList(),notifications.countByUser_IdAndReadAtIsNull(userId),p,rows.getTotalPages());}
 @Transactional public long unread(String userId){return notifications.countByUser_IdAndReadAtIsNull(userId);}
 @Transactional public void read(String userId,String id){if(notifications.markRead(id,userId,Instant.now())==0&&!notifications.existsByIdAndUser_Id(id,userId))throw new NoSuchElementException("Notification not found");}
 @Transactional public int readAll(String userId){return notifications.markAllRead(userId,Instant.now());}

 @Transactional
 public void create(User recipient, String type, String title, String message,
                    String targetType, String targetId, User actor) {
     notifications.save(new Notification(
         recipient, type, title, message, targetType, targetId, actor
     ));
 }

}
