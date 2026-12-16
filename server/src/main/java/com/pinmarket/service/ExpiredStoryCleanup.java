package com.pinmarket.service;

import com.pinmarket.domain.Story;
import com.pinmarket.repository.StoryRepository;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiredStoryCleanup {
    private static final Logger log =
        LoggerFactory.getLogger(ExpiredStoryCleanup.class);

    private final StoryRepository stories;
    private final MinioStorageService storage;

    public ExpiredStoryCleanup(
        StoryRepository stories,
        MinioStorageService storage
    ) {
        this.stories = stories;
        this.storage = storage;
    }

    @Scheduled(fixedDelayString = "${app.stories.cleanup-delay-ms:60000}")
    public void removeExpiredStories() {
        List<Story> expired =
            stories.findTop100ByExpiresAtBeforeOrderByExpiresAtAsc(Instant.now());

        for (Story story : expired) {
            String key = story.getObjectKey();

            if ("text/plain".equals(story.getContentType())) {
                if (key != null) {
                    log.error("Skipping text Story {} with unexpected media key",
                        story.getId());
                    continue;
                }
                stories.deleteById(story.getId());
                log.info("Removed expired text Story {}", story.getId());
                continue;
            }

            if (key == null || !key.startsWith("stories/") ||
                key.length() <= "stories/".length()) {
                log.error("Skipping Story {} with invalid object key", story.getId());
                continue;
            }

            try {
                storage.delete(key);
                stories.deleteById(story.getId());
                log.info("Removed expired Story {}", story.getId());
            } catch (Exception e) {
                log.error("Could not clean expired Story {}; it will be retried",
                    story.getId(), e);
            }
        }
    }
}
