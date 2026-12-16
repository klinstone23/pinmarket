package com.pinmarket.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.eq;

import com.pinmarket.domain.*;
import com.pinmarket.repository.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

class MessagingAttachmentTest {

    private ConversationRepository conversations;
    private MessageAttachmentRepository attachments;
    private MessagingService service;

    private User sender;
    private User recipient;
    private User outsider;
    private Conversation conversation;
    private Message message;

    @BeforeEach
    void setUp() {
        conversations = mock(ConversationRepository.class);
        attachments = mock(MessageAttachmentRepository.class);

        sender = new User("Seller", "seller@test.local", "hash");
        recipient = new User("Customer", "customer@test.local", "hash");
        outsider = new User("Outsider", "outsider@test.local", "hash");

        conversation = new Conversation(sender, recipient);
        message = new Message(conversation, sender, "", null);

        service = new MessagingService(
            conversations,
            mock(MessageRepository.class),
            mock(UserRepository.class),
            mock(StoryRepository.class),
            mock(NotificationService.class),
            attachments,
            mock(MinioStorageService.class)
        );

        when(conversations.findForParticipant(
            eq(conversation.getId()), anyString()
        )).thenAnswer(invocation -> {
            String userId = invocation.getArgument(1);
            return conversation.includes(userId)
                ? Optional.of(conversation)
                : Optional.empty();
        });
    }

    @Test
    void senderCannotOpenViewOnceImage() {
        MessageAttachment attachment = attachment(true);
        when(attachments.findById(attachment.getId()))
            .thenReturn(Optional.of(attachment));

        assertThatThrownBy(() ->
            service.getAttachment(sender.getId(), attachment.getId())
        ).isInstanceOf(AccessDeniedException.class)
         .hasMessageContaining("sender cannot open");

        verify(attachments, never()).consumeViewOnce(anyString());
    }

    @Test
    void recipientCanOpenViewOnceImageOnlyOnce() {
        MessageAttachment attachment = attachment(true);

        when(attachments.findById(attachment.getId()))
            .thenReturn(Optional.of(attachment));

        when(attachments.consumeViewOnce(attachment.getId()))
            .thenReturn(1, 0);

        assertThat(service.getAttachment(
            recipient.getId(), attachment.getId()
        )).isSameAs(attachment);

        assertThatThrownBy(() ->
            service.getAttachment(recipient.getId(), attachment.getId())
        ).isInstanceOf(AccessDeniedException.class)
         .hasMessageContaining("already been opened");

        verify(attachments, times(2))
            .consumeViewOnce(attachment.getId());
    }

    @Test
    void normalImageCanBeOpenedByBothParticipants() {
        MessageAttachment attachment = attachment(false);

        when(attachments.findById(attachment.getId()))
            .thenReturn(Optional.of(attachment));

        assertThat(service.getAttachment(
            sender.getId(), attachment.getId()
        )).isSameAs(attachment);

        assertThat(service.getAttachment(
            recipient.getId(), attachment.getId()
        )).isSameAs(attachment);

        verify(attachments, never()).consumeViewOnce(anyString());
    }

    @Test
    void outsiderCannotOpenConversationAttachment() {
        MessageAttachment attachment = attachment(true);

        when(attachments.findById(attachment.getId()))
            .thenReturn(Optional.of(attachment));

        assertThatThrownBy(() ->
            service.getAttachment(outsider.getId(), attachment.getId())
        ).isInstanceOf(java.util.NoSuchElementException.class)
         .hasMessageContaining("Conversation not found");

        verify(attachments, never()).consumeViewOnce(anyString());
    }

    private MessageAttachment attachment(boolean viewOnce) {
        return new MessageAttachment(
            message,
            sender,
            "messages/test-image",
            "image/jpeg",
            1024,
            viewOnce
        );
    }
}
