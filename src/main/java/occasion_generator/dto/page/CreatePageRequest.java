package occasion_generator.dto.page;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import occasion_generator.entity.CopyLanguage;

public record CreatePageRequest(
    @NotBlank @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*", message = "Slug must use lowercase letters, numbers and hyphens")
    @Size(max = 80) String slug,
    @NotBlank @Size(max = 120) String title,
    @NotBlank @Size(max = 5000) String message,
    @NotBlank String templateKey,
    CopyLanguage language,
    @Size(max = 100) String creatorName
) { }
