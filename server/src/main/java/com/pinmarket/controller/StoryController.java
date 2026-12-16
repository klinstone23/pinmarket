package com.pinmarket.controller;

import com.pinmarket.dto.ApiDtos.StoryDto;
import com.pinmarket.dto.ApiDtos.StoryEngagementUserDto;
import com.pinmarket.service.StoryService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/stories")
public class StoryController {
    private final StoryService stories;

    public StoryController(StoryService stories) {
        this.stories = stories;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','SELLER','SUPER_ADMIN')")
    public List<StoryDto> feed(Authentication auth) {
        return stories.feed(auth.getName());
    }

    @GetMapping("/{id}/viewers")
    @PreAuthorize("hasAnyRole('SELLER','SUPER_ADMIN')")
    public List<StoryEngagementUserDto> viewers(Authentication auth, @PathVariable String id) {
        return stories.viewers(auth.getName(), id);
    }

    @GetMapping("/{id}/likes")
    @PreAuthorize("hasAnyRole('SELLER','SUPER_ADMIN')")
    public List<StoryEngagementUserDto> likers(Authentication auth, @PathVariable String id) {
        return stories.likers(auth.getName(), id);
    }

    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasAnyRole('SELLER','SUPER_ADMIN')")
    public StoryDto publish(
        Authentication auth,
        @RequestParam("image") MultipartFile media,
        @RequestParam("caption") String caption
    ) {
        return stories.publish(auth.getName(), media, caption);
    }

    @PostMapping("/text")
    @PreAuthorize("hasAnyRole('SELLER','SUPER_ADMIN')")
    public StoryDto publishText(
        Authentication auth,
        @RequestBody java.util.Map<String, String> body
    ) {
        return stories.publishText(
            auth.getName(),
            body == null ? null : body.get("text"),
            body == null ? null : body.get("backgroundStyle")
        );
    }

    @PostMapping("/{id}/views")
    @PreAuthorize("hasAnyRole('CUSTOMER','SELLER','SUPER_ADMIN')")
    public void view(Authentication auth, @PathVariable String id) {
        stories.view(auth.getName(), id);
    }

    @PostMapping("/{id}/likes")
    @PreAuthorize("hasAnyRole('CUSTOMER','SELLER','SUPER_ADMIN')")
    public void like(Authentication auth, @PathVariable String id) {
        stories.toggleLike(auth.getName(), id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER','SUPER_ADMIN')")
    public void delete(Authentication auth, @PathVariable String id) {
        stories.delete(auth.getName(), id);
    }
}
