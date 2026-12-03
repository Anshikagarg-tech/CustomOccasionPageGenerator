package occasion_generator.dto.page;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import occasion_generator.entity.CopyLanguage;

public record UpdatePageRequest(
    @NotBlank @Size(max = 120) String title,
    @NotBlank @Size(max = 5000) String message,
    @NotBlank String templateKey,
    CopyLanguage language,
    @Size(max = 100) String creatorName
) { }
