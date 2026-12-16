package com.pinmarket.service;

import com.pinmarket.domain.*;
import com.pinmarket.dto.ApiDtos.*;
import com.pinmarket.repository.*;
import java.time.Instant;
import java.util.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MessagingService {
    private final ConversationRepository conversations;
    private final MessageRepository messages;
    private final UserRepository users;
    private final StoryRepository stories;
    private final NotificationService notifications;
    private final MessageAttachmentRepository attachments;
    private final MinioStorageService storage;

    public MessagingService(
        ConversationRepository conversations,
        MessageRepository messages,
        UserRepository users,
        StoryRepository stories,
        NotificationService notifications,
        MessageAttachmentRepository attachments,
        MinioStorageService storage
    ) {
        this.conversations = conversations;
        this.messages = messages;
        this.users = users;
        this.stories = stories;
        this.notifications = notifications;
        this.attachments = attachments;
        this.storage = storage;
    }

    @Transactional(readOnly = true)
    public List<ConversationDto> list(String userId) {
        return conversations.findAllForUser(userId).stream()
            .map(c -> conversationDto(c, userId))
            .toList();
    }

    @Transactional
    public ConversationDto start(String userId, StartConversationRequest request) {
        User sender = user(userId);
        User recipient = user(request.recipientId());

        validatePair(sender, recipient);

        if (request.storyId() != null && !request.storyId().isBlank()) {
            Story story = story(request.storyId());
            if (!story.getSeller().getId().equals(recipient.getId())) {
                throw new IllegalArgumentException(
                    "The selected Story does not belong to this recipient"
                );
            }
        }

        Conversation conversation = findOrCreate(sender, recipient);
        return conversationDto(conversation, userId);
    }

    @Transactional(readOnly = true)
    public List<MessageDto> getMessages(String userId, String conversationId) {
        Conversation conversation = conversation(userId, conversationId);

        return messages.findByConversation_IdOrderByCreatedAtAsc(
            conversation.getId(),
            org.springframework.data.domain.Sort.by("createdAt").ascending()
        ).stream().map(this::messageDto).toList();
    }

    @Transactional
    public MessageDto send(
        String userId, String conversationId, SendMessageRequest request
    ) {
        User sender = user(userId);
        Conversation conversation = conversation(userId, conversationId);
        User recipient = conversation.otherParticipant(userId);

        String body = request.body() == null ? "" : request.body().trim();
        if (body.isEmpty() || body.length() > 2000) {
            throw new IllegalArgumentException(
                "Message must contain between 1 and 2000 characters"
            );
        }

        Story story = null;
        if (request.storyId() != null && !request.storyId().isBlank()) {
            story = story(request.storyId());
            if (!story.getSeller().getId().equals(recipient.getId())) {
                throw new IllegalArgumentException(
                    "This Story does not belong to the conversation recipient"
                );
            }
        }

        Message saved = messages.save(
            new Message(conversation, sender, body, story)
        );
        conversation.touch();

        notifications.create(
            recipient,
            "NEW_MESSAGE",
            "New message",
            "New message from " + sender.getName(),
            "CONVERSATION",
            conversation.getId(),
            sender
        );

        return messageDto(saved);
    }

    @Transactional
    public MessageDto sendWithAttachments(
        String userId,
        String conversationId,
        String body,
        String storyId,
        List<MultipartFile> images,
        boolean viewOnce
    ) {
        User sender = user(userId);
        Conversation conversation = conversation(userId, conversationId);
        User recipient = conversation.otherParticipant(userId);

        String text = body == null ? "" : body.trim();
        if (text.length() > 2000) {
            throw new IllegalArgumentException("Message text cannot exceed 2000 characters");
        }

        List<MultipartFile> files = images == null
            ? List.of()
            : images.stream()
                .filter(file -> file != null && !file.isEmpty())
                .toList();

        if (text.isEmpty() && files.isEmpty()) {
            throw new IllegalArgumentException("Add a message or at least one image");
        }
        if (files.size() > 4) {
            throw new IllegalArgumentException("You can attach at most 4 images per message");
        }

        long totalBytes = 0;
        for (MultipartFile file : files) {
            if (file.getSize() > 5L * 1024 * 1024) {
                throw new IllegalArgumentException("Each image must be 5 MB or smaller");
            }
            totalBytes += file.getSize();
        }
        if (totalBytes > 20L * 1024 * 1024) {
            throw new IllegalArgumentException("Total image size cannot exceed 20 MB");
        }

        Story selectedStory = null;
        if (storyId != null && !storyId.isBlank()) {
            selectedStory = story(storyId);
            if (!selectedStory.getSeller().getId().equals(recipient.getId())) {
                throw new IllegalArgumentException(
                    "This Story does not belong to the conversation recipient"
                );
            }
        }

        Message saved = messages.save(
            new Message(conversation, sender, text, selectedStory)
        );
        conversation.touch();

        List<String> uploadedKeys = new ArrayList<>();

        try {
            for (MultipartFile file : files) {
                byte[] bytes = file.getBytes();

                if (bytes.length == 0 || bytes.length > 5L * 1024 * 1024) {
                    throw new IllegalArgumentException("Invalid image size");
                }

                String contentType = detectMessageImage(bytes);
                String objectKey = "messages/" + UUID.randomUUID();

                storage.put(objectKey, contentType, bytes);
                uploadedKeys.add(objectKey);

                attachments.save(new MessageAttachment(
                    saved, sender, objectKey, contentType, bytes.length,
                    viewOnce
                ));
            }

            notifications.create(
                recipient,
                "NEW_MESSAGE",
                "New message",
                "New message from " + sender.getName(),
                "CONVERSATION",
                conversation.getId(),
                sender
            );

            return messageDto(saved);
        } catch (Exception e) {
            for (String key : uploadedKeys) {
                try {
                    storage.delete(key);
                } catch (Exception cleanupError) {
                    e.addSuppressed(cleanupError);
                }
            }
            throw new IllegalStateException("Unable to send message with images", e);
        }
    }

    private String detectMessageImage(byte[] bytes) {
        if (bytes.length >= 3
            && (bytes[0] & 0xff) == 0xff
            && (bytes[1] & 0xff) == 0xd8
            && (bytes[2] & 0xff) == 0xff) {
            return "image/jpeg";
        }

        if (bytes.length >= 8
            && (bytes[0] & 0xff) == 0x89
            && bytes[1] == 0x50
            && bytes[2] == 0x4e
            && bytes[3] == 0x47
            && bytes[4] == 0x0d
            && bytes[5] == 0x0a
            && bytes[6] == 0x1a
            && bytes[7] == 0x0a) {
            return "image/png";
        }

        if (bytes.length >= 12
            && bytes[0] == 0x52
            && bytes[1] == 0x49
            && bytes[2] == 0x46
            && bytes[3] == 0x46
            && bytes[8] == 0x57
            && bytes[9] == 0x45
            && bytes[10] == 0x42
            && bytes[11] == 0x50) {
            return "image/webp";
        }

        throw new IllegalArgumentException(
            "Only valid JPEG, PNG and WebP images are accepted"
        );
    }

    @Transactional
    public MessageAttachment getAttachment(String userId, String attachmentId) {
        MessageAttachment attachment = attachments.findById(attachmentId)
            .orElseThrow(() -> new NoSuchElementException("Image not found"));

        Conversation conversation = conversation(
            userId,
            attachment.getMessage().getConversation().getId()
        );

        if (attachment.isViewOnce()) {
            String senderId = attachment.getMessage().getSender().getId();

            if (senderId.equals(userId)) {
                throw new AccessDeniedException(
                    "The sender cannot open a view-once image"
                );
            }

            conversation.otherParticipant(userId);

            if (attachments.consumeViewOnce(attachmentId) != 1) {
                throw new AccessDeniedException(
                    "This view-once image has already been opened"
                );
            }
        }

        return attachment;
    }

    @Transactional
    public int markRead(String userId, String conversationId) {
        Conversation conversation = conversation(userId, conversationId);

        return messages.markReceivedMessagesRead(
            conversation.getId(), userId, Instant.now()
        );
    }

    private Conversation findOrCreate(User a, User b) {
        String first = a.getId().compareTo(b.getId()) < 0
            ? a.getId() : b.getId();
        String second = a.getId().compareTo(b.getId()) < 0
            ? b.getId() : a.getId();

        return conversations.findByParticipantA_IdAndParticipantB_Id(
            first, second
        ).orElseGet(() -> conversations.save(new Conversation(a, b)));
    }

    private ConversationDto conversationDto(Conversation c, String userId) {
        User other = c.otherParticipant(userId);
        Optional<Message> latest =
            messages.findTopByConversation_IdOrderByCreatedAtDesc(c.getId());

        long unread = messages
            .countByConversation_IdAndSender_IdNotAndReadAtIsNull(
                c.getId(), userId
            );

        String role = other.hasRole("SELLER") ? "SELLER"
            : other.hasRole("ADMIN") ? "ADMIN" : "CUSTOMER";

        return new ConversationDto(
            c.getId(),
            other.getId(),
            other.getName(),
            other.getSeller() == null ? null : other.getSeller().getShopName(),
            role,
            latest.map(Message::getBody).orElse(null),
            latest.map(Message::getCreatedAt).orElse(c.getCreatedAt()),
            unread
        );
    }

    private MessageDto messageDto(Message m) {
        List<MessageAttachmentDto> imageDtos =
            attachments.findByMessage_IdOrderByCreatedAtAsc(m.getId())
                .stream()
                .map(a -> new MessageAttachmentDto(
                    a.getId(),
                    "/api/messages/attachments/" + a.getId(),
                    a.getContentType(),
                    a.getSizeBytes(),
                    a.isViewOnce(),
                    a.getRecipientViewedAt()
                ))
                .toList();

        return new MessageDto(
            m.getId(),
            m.getSender().getId(),
            m.getSender().getName(),
            m.getBody(),
            m.getStory() == null ? null : m.getStory().getId(),
            m.getStory() == null ? null : m.getStory().getCaption(),
            m.getCreatedAt(),
            m.getReadAt(),
            imageDtos
        );
    }

    private Conversation conversation(String userId, String id) {
        return conversations.findForParticipant(id, userId)
            .orElseThrow(() -> new NoSuchElementException(
                "Conversation not found"
            ));
    }

    private User user(String id) {
        return users.findById(id)
            .orElseThrow(() -> new NoSuchElementException(
                "Account not found"
            ));
    }

    private Story story(String id) {
        return stories.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Story not found"));
    }

    private void validatePair(User sender, User recipient) {
        if (!sender.isEnabled() || !recipient.isEnabled()) {
            throw new AccessDeniedException("This account cannot use messaging");
        }
        if (sender.getId().equals(recipient.getId())) {
            throw new IllegalArgumentException(
                "You cannot start a conversation with yourself"
            );
        }
        if (!sender.hasRole("CUSTOMER") && !sender.hasRole("SELLER")) {
            throw new AccessDeniedException("This account cannot use messaging");
        }
        if (!recipient.hasRole("CUSTOMER") && !recipient.hasRole("SELLER")) {
            throw new IllegalArgumentException(
                "This account cannot receive private messages"
            );
        }
    }
}
