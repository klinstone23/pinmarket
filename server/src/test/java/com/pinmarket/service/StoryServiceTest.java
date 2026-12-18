package com.pinmarket.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.pinmarket.domain.Role;
import com.pinmarket.domain.SellerProfile;
import com.pinmarket.domain.Story;
import com.pinmarket.domain.User;
import com.pinmarket.repository.StoryRepository;
import com.pinmarket.repository.UserRepository;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

class StoryServiceTest {

    @TempDir
    Path tempDir;

    private StoryRepository stories;
    private UserRepository users;
    private MinioStorageService storage;
    private JdbcTemplate jdbc;
    private StoryService service;
    private User seller;

    @BeforeEach
    void setUp() throws Exception {
        stories = mock(StoryRepository.class);
        users = mock(UserRepository.class);
        storage = mock(MinioStorageService.class);
        jdbc = mock(JdbcTemplate.class);

        seller = new User("Test Seller", "seller@example.test", "hash");
        seller.addRole(new Role("SELLER"));
        seller.setSeller(new SellerProfile("Test Shop", "237600000000"));

        when(users.findByIdForUpdate(seller.getId()))
            .thenReturn(Optional.of(seller));
        when(stories.countBySeller_IdAndExpiresAtAfter(eq(seller.getId()), any()))
            .thenReturn(0L);
        when(stories.save(any(Story.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        when(jdbc.queryForObject(anyString(), eq(Long.class), any(Object[].class)))
            .thenReturn(0L);
        when(jdbc.queryForObject(anyString(), eq(Integer.class), any(Object[].class)))
            .thenReturn(0);

        when(storage.presigned(anyString()))
            .thenReturn("https://localhost:9000/pinmarket/stories/test?signature=test");

        service = new StoryService(stories, users, storage, jdbc, "/minio");
    }

    @Test
    void publishesPngImageAndKeepsImageCompatibility() throws Exception {
        byte[] pngHeader = {
            (byte) 137, 80, 78, 71, 13, 10, 26, 10, 0, 0, 0, 0
        };

        MockMultipartFile image = new MockMultipartFile(
            "image", "story.png", "image/png", pngHeader
        );

        var result = service.publish(seller.getId(), image, "New product");

        assertEquals("image/png", result.contentType());
        verify(storage).put(startsWith("stories/"), eq("image/png"), eq(pngHeader));
        verify(stories).save(any(Story.class));
    }

    @Test
    void publishesValidShortMp4ThroughStreamingStorageMethod() throws Exception {
        Path video = createMp4(1);
        byte[] bytes = Files.readAllBytes(video);

        MockMultipartFile media = new MockMultipartFile(
            "image", "story.mp4", "video/mp4", bytes
        );

        var result = service.publish(seller.getId(), media, "New video");

        assertEquals("video/mp4", result.contentType());
        verify(storage).put(
            startsWith("stories/"),
            eq("video/mp4"),
            any(InputStream.class),
            eq((long) bytes.length)
        );
        verify(stories).save(any(Story.class));
    }

    @Test
    void publishesVideoLongerThan90Seconds() throws Exception {
        Path video = createMp4(91);
        byte[] bytes = Files.readAllBytes(video);

        MockMultipartFile media = new MockMultipartFile(
            "image", "long-story.mp4", "video/mp4", bytes
        );

        var result = service.publish(seller.getId(), media, "Long video");

        assertEquals("video/mp4", result.contentType());
        verify(storage).put(
            startsWith("stories/"),
            eq("video/mp4"),
            any(InputStream.class),
            eq((long) bytes.length)
        );
        verify(stories).save(any(Story.class));
    }

    @Test
    void rejectsMp4LargerThan50MbBeforeUploading() throws Exception {
        byte[] header = {
            0, 0, 0, 24, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm'
        };

        MultipartFile media = mock(MultipartFile.class);
        when(media.isEmpty()).thenReturn(false);
        when(media.getSize()).thenReturn(50L * 1024 * 1024 + 1);
        when(media.getInputStream()).thenReturn(new ByteArrayInputStream(header));

        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> service.publish(seller.getId(), media, "Oversized video")
        );

        assertTrue(error.getMessage().contains("50 MB"));
        verifyNoInteractions(storage);
        verify(media, never()).transferTo(any(Path.class));
        verify(stories, never()).save(any(Story.class));
    }

    @Test
    void rejectsUnsupportedMedia() {
        MockMultipartFile media = new MockMultipartFile(
            "image", "invalid.txt", "text/plain", "not an image or video".getBytes()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.publish(seller.getId(), media, "Invalid file")
        );

        verifyNoInteractions(storage);
        verify(stories, never()).save(any(Story.class));
    }


    @Test
    void publishesTextStoryWithoutUploadingMedia() throws Exception {
        var result = service.publishText(
            seller.getId(), "  New collection available!  ", "sunset"
        );

        assertEquals("New collection available!", result.caption());
        assertEquals("text/plain", result.contentType());
        assertNull(result.mediaUrl());
        assertEquals("sunset", result.backgroundStyle());
        verify(stories).save(argThat(story ->
            story.getObjectKey() == null &&
            story.getSizeBytes() == 0 &&
            "text/plain".equals(story.getContentType()) &&
            "sunset".equals(story.getBackgroundStyle())
        ));
        verify(storage, never()).put(anyString(), anyString(), any(byte[].class));
        verify(storage, never()).presigned(anyString());
    }

    @Test
    void rejectsTextStoryWithInvalidBackgroundStyle() {
        assertThrows(
            IllegalArgumentException.class,
            () -> service.publishText(seller.getId(), "Hello", "not-a-style")
        );

        verify(stories, never()).save(any(Story.class));
        verifyNoInteractions(storage);
    }

    @Test
    void rejectsTextStoryWhenSellerAlreadyHas25ActiveStories() {
        when(stories.countBySeller_IdAndExpiresAtAfter(eq(seller.getId()), any()))
            .thenReturn(25L);

        assertThrows(
            RuntimeException.class,
            () -> service.publishText(seller.getId(), "Hello", "ocean")
        );

        verify(stories, never()).save(any(Story.class));
        verifyNoInteractions(storage);
    }


    private Path createMp4(int seconds) throws Exception {
        Path output = tempDir.resolve("story-" + seconds + ".mp4");

        Process process = new ProcessBuilder(
            "ffmpeg",
            "-v", "error",
            "-f", "lavfi",
            "-i", "color=c=black:s=32x32:r=1",
            "-t", String.valueOf(seconds),
            "-an",
            "-c:v", "mpeg4",
            "-movflags", "+faststart",
            "-y",
            output.toString()
        ).redirectErrorStream(true).start();

        String outputText = new String(process.getInputStream().readAllBytes());
        assertEquals(0, process.waitFor(), "Could not create MP4 fixture: " + outputText);
        assertTrue(Files.size(output) > 12, "Generated MP4 fixture is empty");

        return output;
    }
}
