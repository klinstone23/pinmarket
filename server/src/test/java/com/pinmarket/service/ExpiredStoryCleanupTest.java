package com.pinmarket.service;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.pinmarket.domain.Story;
import com.pinmarket.domain.User;
import com.pinmarket.repository.StoryRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExpiredStoryCleanupTest {

    private Story createStory(String objectKey) {
        User seller = new User("Seller", "seller@example.test", "hash");
        return new Story(
            seller,
            "Story test",
            objectKey,
            "video/mp4",
            1024,
            Instant.now().minusSeconds(60)
        );
    }

    @Test
    void deletesExpiredStoryMediaAndDatabaseRecord() throws Exception {
        StoryRepository repository = mock(StoryRepository.class);
        MinioStorageService storage = mock(MinioStorageService.class);
        Story story = createStory("stories/expired-video");

        when(repository.findTop100ByExpiresAtBeforeOrderByExpiresAtAsc(any()))
            .thenReturn(List.of(story));

        new ExpiredStoryCleanup(repository, storage).removeExpiredStories();

        verify(storage).delete("stories/expired-video");
        verify(repository).deleteById(story.getId());
    }

    @Test
    void doesNotDeleteObjectsOutsideStoriesPrefix() throws Exception {
        StoryRepository repository = mock(StoryRepository.class);
        MinioStorageService storage = mock(MinioStorageService.class);
        Story story = createStory("products/unrelated-image");

        when(repository.findTop100ByExpiresAtBeforeOrderByExpiresAtAsc(any()))
            .thenReturn(List.of(story));

        new ExpiredStoryCleanup(repository, storage).removeExpiredStories();

        verifyNoInteractions(storage);
        verify(repository, never()).deleteById(anyString());
    }

    @Test
    void retainsDatabaseRecordWhenMinioDeletionFails() throws Exception {
        StoryRepository repository = mock(StoryRepository.class);
        MinioStorageService storage = mock(MinioStorageService.class);
        Story story = createStory("stories/retry-video");

        when(repository.findTop100ByExpiresAtBeforeOrderByExpiresAtAsc(any()))
            .thenReturn(List.of(story));
        doThrow(new RuntimeException("MinIO unavailable"))
            .when(storage).delete("stories/retry-video");

        new ExpiredStoryCleanup(repository, storage).removeExpiredStories();

        verify(storage).delete("stories/retry-video");
        verify(repository, never()).deleteById(anyString());
    }

    @Test
    void deletesExpiredTextStoryFromDatabaseWithoutCallingMinio() {
        StoryRepository repository = mock(StoryRepository.class);
        MinioStorageService storage = mock(MinioStorageService.class);
        User seller = new User("Seller", "seller@example.test", "hash");
        Story story = new Story(
            seller,
            "Text Story",
            null,
            "text/plain",
            0,
            Instant.now().minusSeconds(60),
            "ocean"
        );

        when(repository.findTop100ByExpiresAtBeforeOrderByExpiresAtAsc(any()))
            .thenReturn(List.of(story));

        new ExpiredStoryCleanup(repository, storage).removeExpiredStories();

        verify(repository).deleteById(story.getId());
        verifyNoInteractions(storage);
    }

    @Test
    void doesNothingWhenThereAreNoExpiredStories() {
        StoryRepository repository = mock(StoryRepository.class);
        MinioStorageService storage = mock(MinioStorageService.class);

        when(repository.findTop100ByExpiresAtBeforeOrderByExpiresAtAsc(any()))
            .thenReturn(List.of());

        new ExpiredStoryCleanup(repository, storage).removeExpiredStories();

        verifyNoInteractions(storage);
        verify(repository, never()).deleteById(anyString());
    }
}
