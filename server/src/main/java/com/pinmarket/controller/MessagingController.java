package com.pinmarket.controller;

import com.pinmarket.dto.ApiDtos.*;
import com.pinmarket.service.MessagingService;
import jakarta.validation.Valid;
import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.pinmarket.domain.MessageAttachment;
import com.pinmarket.service.MinioStorageService;

@RestController
@RequestMapping("/api/messages")
@PreAuthorize("hasAnyRole('CUSTOMER','SELLER')")
public class MessagingController {
    private final MessagingService messaging;
    private final MinioStorageService storage;

    public MessagingController(
        MessagingService messaging,
        MinioStorageService storage
    ) {
        this.messaging = messaging;
        this.storage = storage;
    }

    @GetMapping("/conversations")
    public List<ConversationDto> conversations(Authentication auth) {
        return messaging.list(auth.getName());
    }

    @PostMapping("/conversations")
    public ConversationDto start(
        Authentication auth,
        @Valid @RequestBody StartConversationRequest request
    ) {
        return messaging.start(auth.getName(), request);
    }

    @GetMapping("/conversations/{id}/messages")
    public List<MessageDto> messages(
        Authentication auth, @PathVariable String id
    ) {
        return messaging.getMessages(auth.getName(), id);
    }

    @PostMapping("/conversations/{id}/messages")
    public MessageDto send(
        Authentication auth,
        @PathVariable String id,
        @Valid @RequestBody SendMessageRequest request
    ) {
        return messaging.send(auth.getName(), id, request);
    }

    @PostMapping(
        value = "/conversations/{id}/messages/attachments",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public MessageDto sendWithAttachments(
        Authentication auth,
        @PathVariable String id,
        @RequestParam(required = false) String body,
        @RequestParam(required = false) String storyId,
        @RequestParam(required = false) List<MultipartFile> images,
        @RequestParam(defaultValue = "false") boolean viewOnce
    ) {
        return messaging.sendWithAttachments(
            auth.getName(), id, body, storyId, images, viewOnce
        );
    }

    @GetMapping("/attachments/{id}")
    public ResponseEntity<InputStreamResource> getAttachment(
        Authentication auth,
        @PathVariable String id
    ) throws Exception {
        MessageAttachment attachment =
            messaging.getAttachment(auth.getName(), id);

        InputStream stream = storage.read(attachment.getObjectKey());

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(attachment.getContentType()))
            .contentLength(attachment.getSizeBytes())
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
            .header(HttpHeaders.CACHE_CONTROL, "no-store, private, max-age=0")
            .header(HttpHeaders.PRAGMA, "no-cache")
            .header(HttpHeaders.EXPIRES, "0")
            .header("X-Content-Type-Options", "nosniff")
            .body(new InputStreamResource(stream));
    }

    @PatchMapping("/conversations/{id}/read")
    public int markRead(Authentication auth, @PathVariable String id) {
        return messaging.markRead(auth.getName(), id);
    }
}
