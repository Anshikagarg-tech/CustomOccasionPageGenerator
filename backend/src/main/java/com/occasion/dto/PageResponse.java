package com.occasion.dto;

import com.occasion.entity.OccasionPage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponse {

    private Long id;
    private String slug;
    private String title;
    private String occasionType;
    private String recipientName;
    private String senderName;
    private String message;
    private LocalDate eventDate;
    private String language;
    private String status;
    private String qrCodeUrl;
    private String shareUrl;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Long creatorId;
    private String creatorName;
    private String creatorEmail;

    private String templateCode;
    private String templateName;
    private boolean supportsReducedMotion;

    private List<MediaResponse> mediaItems;
    private long viewCount;

    public static PageResponse fromEntity(OccasionPage page, String baseUrl, long viewCount) {
        List<MediaResponse> mediaResponses = page.getMediaItems() == null
                ? Collections.emptyList()
                : page.getMediaItems().stream()
                .map(MediaResponse::fromEntity)
                .collect(Collectors.toList());

        String cleanBaseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;

        return PageResponse.builder()
                .id(page.getId())
                .slug(page.getSlug())
                .title(page.getTitle())
                .occasionType(page.getOccasionType())
                .recipientName(page.getRecipientName())
                .senderName(page.getSenderName())
                .message(page.getMessage())
                .eventDate(page.getEventDate())
                .language(page.getLanguage())
                .status(page.getStatus())
                .qrCodeUrl(page.getQrCodeUrl())
                .shareUrl(cleanBaseUrl + "/p/" + page.getSlug())
                .publishedAt(page.getPublishedAt())
                .createdAt(page.getCreatedAt())
                .updatedAt(page.getUpdatedAt())
                .creatorId(page.getCreator().getId())
                .creatorName(page.getCreator().getName())
                .creatorEmail(page.getCreator().getEmail())
                .templateCode(page.getTemplate().getCode())
                .templateName(page.getTemplate().getName())
                .supportsReducedMotion(page.getTemplate().isSupportsReducedMotion())
                .mediaItems(mediaResponses)
                .viewCount(viewCount)
                .build();
    }
}