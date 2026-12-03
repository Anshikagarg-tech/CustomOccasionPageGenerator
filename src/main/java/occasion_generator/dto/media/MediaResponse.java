package occasion_generator.dto.media;

import java.time.LocalDateTime;

public record MediaResponse(Long id, String originalFilename, String contentType,
                            Long fileSize, String imageUrl, LocalDateTime uploadedAt) { }
