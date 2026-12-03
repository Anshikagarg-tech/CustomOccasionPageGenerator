package com.occasion.controller;

import com.occasion.entity.Template;
import com.occasion.service.PageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
public class TemplateApiController {

    private final PageService pageService;

    @GetMapping
    public ResponseEntity<List<TemplateSummary>> getActiveTemplates(
            @RequestParam(required = false) String occasionType) {

        List<TemplateSummary> templates = pageService.getActiveTemplates().stream()
                .filter(template -> matchesOccasionType(template, occasionType))
                .map(TemplateSummary::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(templates);
    }

    private boolean matchesOccasionType(Template template, String occasionType) {
        if (occasionType == null || occasionType.isBlank()) {
            return true;
        }
        String requested = occasionType.trim().toUpperCase(Locale.ROOT);
        String templateType = template.getOccasionType() != null
                ? template.getOccasionType().trim().toUpperCase(Locale.ROOT)
                : "ALL";
        return "ALL".equals(templateType) || templateType.equals(requested);
    }

    public record TemplateSummary(
            Long id,
            String code,
            String name,
            String description,
            String occasionType,
            String previewImageUrl,
            boolean supportsReducedMotion,
            boolean active
    ) {
        public static TemplateSummary fromEntity(Template template) {
            return new TemplateSummary(
                    template.getId(),
                    template.getCode(),
                    template.getName(),
                    template.getDescription(),
                    template.getOccasionType(),
                    template.getPreviewImageUrl(),
                    template.isSupportsReducedMotion(),
                    template.isActive()
            );
        }
    }
}