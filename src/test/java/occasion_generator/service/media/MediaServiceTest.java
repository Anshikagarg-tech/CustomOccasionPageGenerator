
package occasion_generator.service.media;

import occasion_generator.repository.MediaRepository;
import occasion_generator.repository.OccasionPageRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MediaServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private OccasionPageRepository pageRepository;

    @TempDir
    Path tempDir;

    private MediaService mediaService;

    @BeforeEach
    void setUp() {
        mediaService = new MediaService(
            mediaRepository,
            pageRepository,
            tempDir.toString()
        );
    }

    @Test
    void shouldRejectEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "empty.png", "image/png", new byte[0]
        );

        assertThrows(IllegalArgumentException.class,
            () -> mediaService.upload(file, null));

        verify(mediaRepository, never()).save(
            org.mockito.ArgumentMatchers.any()
        );
    }

    @Test
    void shouldRejectUnsupportedFileType() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "document.pdf", "application/pdf",
            "sample".getBytes()
        );

        assertThrows(IllegalArgumentException.class,
            () -> mediaService.upload(file, null));

        verify(mediaRepository, never()).save(
            org.mockito.ArgumentMatchers.any()
        );
    }

    @Test
    void shouldRejectFileLargerThanFiveMB() {
        byte[] largeContent = new byte[5 * 1024 * 1024 + 1];

        MockMultipartFile file = new MockMultipartFile(
            "file", "large.png", "image/png", largeContent
        );

        assertThrows(IllegalArgumentException.class,
            () -> mediaService.upload(file, null));

        verify(mediaRepository, never()).save(
            org.mockito.ArgumentMatchers.any()
        );
    }

    @Test
    void shouldRejectInvalidImageContent() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", "fake.png", "image/png",
            "This is not an image".getBytes()
        );

        assertThrows(IllegalArgumentException.class,
            () -> mediaService.upload(file, null));

        verify(mediaRepository, never()).save(
            org.mockito.ArgumentMatchers.any()
        );
    }
}
