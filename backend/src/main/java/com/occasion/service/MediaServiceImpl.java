package com.occasion.service;

import com.occasion.dto.MediaResponse;
import com.occasion.entity.Media;
import com.occasion.entity.OccasionPage;
import com.occasion.repository.MediaRepository;
import com.occasion.repository.OccasionPageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024;
    private static final int MAX_MEDIA_PER_PAGE = 10;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private final MediaRepository mediaRepository;
    private final OccasionPageRepository occasionPageRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Override
    @Transactional
    public MediaResponse uploadMedia(Long pageId, MultipartFile file, String caption) {
        OccasionPage page = occasionPageRepository.findById(pageId)
                .orElseThrow(() -> new IllegalArgumentException("Occasion page not found with id: " + pageId));

        validateFile(file, pageId);

        String originalFilename = sanitizeOriginalFilename(file.getOriginalFilename());
        String extension = extractExtension(originalFilename, file.getContentType());
        String storedFileName = UUID.randomUUID() + extension;

        try {
            Path pageDirectory = getPageDirectory(pageId);
            Files.createDirectories(pageDirectory);

            Path targetPath = pageDirectory.resolve(storedFileName).normalize();
            if (!targetPath.startsWith(pageDirectory)) {
                throw new IllegalArgumentException("Invalid file destination path");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            int nextOrder = (int) mediaRepository.countByOccasionPageId(pageId);
            String cleanCaption = (caption != null && !caption.isBlank()) ? caption.trim() : null;

            Media media = Media.builder()
                    .fileName(storedFileName)
                    .originalFileName(originalFilename)
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .fileUrl("/uploads/pages/" + pageId + "/" + storedFileName)
                    .caption(cleanCaption)
                    .displayOrder(nextOrder)
                    .occasionPage(page)
                    .build();

            Media saved = mediaRepository.save(media);
            return MediaResponse.fromEntity(saved);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store uploaded file for page id: " + pageId, ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaResponse> getMediaByPageId(Long pageId) {
        if (!occasionPageRepository.existsById(pageId)) {
            throw new IllegalArgumentException("Occasion page not found with id: " + pageId);
        }
        return mediaRepository.findByOccasionPageIdOrderByDisplayOrderAsc(pageId).stream()
                .map(MediaResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteMedia(Long pageId, Long mediaId) {
        Media media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new IllegalArgumentException("Media not found with id: " + mediaId));

        if (!media.getOccasionPage().getId().equals(pageId)) {
            throw new IllegalArgumentException("Media does not belong to occasion page id: " + pageId);
        }

        deletePhysicalFile(pageId, media.getFileName());
        mediaRepository.delete(media);
    }

    @Override
    @Transactional
    public void copyMediaForPage(OccasionPage sourcePage, OccasionPage targetPage) {
        List<Media> sourceMediaList = mediaRepository.findByOccasionPageIdOrderByDisplayOrderAsc(sourcePage.getId());
        if (sourceMediaList.isEmpty()) {
            return;
        }

        try {
            Path sourceDir = getPageDirectory(sourcePage.getId());
            Path targetDir = getPageDirectory(targetPage.getId());
            Files.createDirectories(targetDir);

            for (Media sourceMedia : sourceMediaList) {
                Path sourceFile = sourceDir.resolve(sourceMedia.getFileName()).normalize();
                if (!Files.exists(sourceFile)) {
                    continue;
                }

                String extension = extractExtension(sourceMedia.getOriginalFileName(), sourceMedia.getContentType());
                String copiedFileName = UUID.randomUUID() + extension;
                Path targetFile = targetDir.resolve(copiedFileName).normalize();

                Files.copy(sourceFile, targetFile, StandardCopyOption.REPLACE_EXISTING);

                Media copiedMedia = Media.builder()
                        .fileName(copiedFileName)
                        .originalFileName(sourceMedia.getOriginalFileName())
                        .contentType(sourceMedia.getContentType())
                        .fileSize(sourceMedia.getFileSize())
                        .fileUrl("/uploads/pages/" + targetPage.getId() + "/" + copiedFileName)
                        .caption(sourceMedia.getCaption())
                        .displayOrder(sourceMedia.getDisplayOrder())
                        .occasionPage(targetPage)
                        .build();

                targetPage.addMedia(copiedMedia);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to copy media files for duplicated page", ex);
        }
    }

    @Override
    public void deleteAllMediaFilesForPage(Long pageId) {
        Path pageDirectory = getPageDirectory(pageId);
        if (!Files.exists(pageDirectory)) {
            return;
        }

        try (Stream<Path> walk = Files.walk(pageDirectory)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to clean up media directory for page id: " + pageId, ex);
        }
    }

    private void validateFile(MultipartFile file, Long pageId) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File size exceeds the 10 MB limit");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Unsupported file type. Allowed formats: JPEG, PNG, WEBP, GIF");
        }
        if (mediaRepository.countByOccasionPageId(pageId) >= MAX_MEDIA_PER_PAGE) {
            throw new IllegalArgumentException("Maximum of " + MAX_MEDIA_PER_PAGE + " media files allowed per page");
        }
    }

    private Path getPageDirectory(Long pageId) {
        return Paths.get(uploadDir, "pages", String.valueOf(pageId)).toAbsolutePath().normalize();
    }

    private void deletePhysicalFile(Long pageId, String fileName) {
        try {
            Path pageDirectory = getPageDirectory(pageId);
            Path targetPath = pageDirectory.resolve(fileName).normalize();
            if (targetPath.startsWith(pageDirectory)) {
                Files.deleteIfExists(targetPath);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to delete media file: " + fileName, ex);
        }
    }

    private String sanitizeOriginalFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "upload.jpg";
        }
        return Paths.get(originalFilename).getFileName().toString();
    }

    private String extractExtension(String filename, String contentType) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < filename.length() - 1) {
            String ext = filename.substring(dotIndex).toLowerCase();
            if (ext.matches("^\\.(jpg|jpeg|png|webp|gif)$")) {
                return ext;
            }
        }
        if (contentType == null) {
            return ".jpg";
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
    }
}