package occasion_generator.dto.page;

import java.time.LocalDateTime;
import occasion_generator.entity.CopyLanguage;
import occasion_generator.entity.PageStatus;

public record PageResponse(Long id, String slug, String title, String message,
                           String templateKey, CopyLanguage language, PageStatus status,
                           String creatorName, String publicUrl, LocalDateTime createdAt,
                           LocalDateTime publishedAt) { }
