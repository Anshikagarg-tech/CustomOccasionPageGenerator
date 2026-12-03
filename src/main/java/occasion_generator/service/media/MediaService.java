package occasion_generator.service.media;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import occasion_generator.dto.media.MediaResponse;
import occasion_generator.entity.Media;
import occasion_generator.entity.OccasionPage;
import occasion_generator.repository.MediaRepository;
import occasion_generator.repository.OccasionPageRepository;

@Service
public class MediaService {
    private static final long MAX_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");

    private final MediaRepository mediaRepository;
    private final OccasionPageRepository pageRepository;
    private final Path uploadDirectory;

    public MediaService(MediaRepository mediaRepository,
                        OccasionPageRepository pageRepository,
                        @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.mediaRepository = mediaRepository;
        this.pageRepository = pageRepository;
        this.uploadDirectory = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public MediaResponse upload(MultipartFile file, Long pageId) throws IOException {
        validate(file);
        Files.createDirectories(uploadDirectory);

        String type = file.getContentType().toLowerCase(Locale.ROOT);
        String extension = type.equals("image/png") ? ".png" : ".jpg";
        String storedName = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(storedName).normalize();
        if (!destination.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid upload path.");
        }
        file.transferTo(destination);

        Media media = new Media();
        String original = file.getOriginalFilename().replace("\\", "/");
        original = original.substring(original.lastIndexOf("/") + 1);
        media.setOriginalFilename(original);
        media.setStoredFilename(storedName);
        media.setContentType(type);
        media.setFileSize(file.getSize());
        media.setFilePath(destination.toString());

        if (pageId != null) {
            OccasionPage page = pageRepository.findById(pageId)
                .orElseThrow(() -> new IllegalArgumentException("Occasion page not found."));
            page.addMedia(media);
        }

        Media saved = mediaRepository.save(media);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Media getById(Long id) {
        return mediaRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Media not found."));
    }

    public MediaResponse toResponse(Media media) {
        return new MediaResponse(media.getId(), media.getOriginalFilename(),
            media.getContentType(), media.getFileSize(), "/api/media/" + media.getId(),
            media.getUploadedAt());
    }

    private void validate(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Please select an image.");
        if (file.getSize() > MAX_SIZE) throw new IllegalArgumentException("Image must be 5 MB or smaller.");
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Only JPEG and PNG images are allowed.");
        }
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Invalid filename.");

        byte[] header = file.getBytes();
        boolean png = header.length >= 8 && (header[0] & 0xff) == 0x89 && header[1] == 0x50
            && header[2] == 0x4e && header[3] == 0x47 && header[4] == 0x0d
            && header[5] == 0x0a && header[6] == 0x1a && header[7] == 0x0a;
        boolean jpeg = header.length >= 3 && (header[0] & 0xff) == 0xff
            && (header[1] & 0xff) == 0xd8 && (header[2] & 0xff) == 0xff;
        if (!(png || jpeg)) throw new IllegalArgumentException("The file content is not a valid JPEG or PNG image.");
    }
}
