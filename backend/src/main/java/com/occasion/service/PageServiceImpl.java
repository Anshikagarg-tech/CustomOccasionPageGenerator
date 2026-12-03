package com.occasion.service;

import com.occasion.dto.CreatePageRequest;
import com.occasion.dto.PageResponse;
import com.occasion.dto.UpdatePageRequest;
import com.occasion.entity.Creator;
import com.occasion.entity.OccasionPage;
import com.occasion.entity.PageView;
import com.occasion.entity.Template;
import com.occasion.repository.CreatorRepository;
import com.occasion.repository.OccasionPageRepository;
import com.occasion.repository.PageViewRepository;
import com.occasion.repository.TemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PageServiceImpl implements PageService {

    private final OccasionPageRepository occasionPageRepository;
    private final CreatorRepository creatorRepository;
    private final TemplateRepository templateRepository;
    private final PageViewRepository pageViewRepository;
    private final MediaService mediaService;
    private final QrCodeService qrCodeService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
    @Transactional
    public PageResponse createPage(CreatePageRequest request) {
        String normalizedEmail = request.getCreatorEmail().trim().toLowerCase(Locale.ROOT);
        Creator creator = creatorRepository.findByEmail(normalizedEmail)
                .map(existing -> {
                    if (request.getCreatorName() != null && !request.getCreatorName().isBlank()) {
                        existing.setName(request.getCreatorName().trim());
                    }
                    return creatorRepository.save(existing);
                })
                .orElseGet(() -> creatorRepository.save(
                        Creator.builder()
                                .name(request.getCreatorName().trim())
                                .email(normalizedEmail)
                                .build()
                ));

        Template template = resolveActiveTemplate(request.getTemplateCode());
        String slug = generateUniqueSlug(request.getTitle(), request.getRecipientName());
        String language = (request.getLanguage() == null || request.getLanguage().isBlank())
                ? "EN"
                : request.getLanguage().trim().toUpperCase(Locale.ROOT);

        OccasionPage page = OccasionPage.builder()
                .slug(slug)
                .title(request.getTitle().trim())
                .occasionType(request.getOccasionType().trim().toUpperCase(Locale.ROOT))
                .recipientName(request.getRecipientName().trim())
                .senderName(request.getSenderName() != null ? request.getSenderName().trim() : null)
                .message(request.getMessage().trim())
                .eventDate(request.getEventDate())
                .language(language)
                .status("DRAFT")
                .creator(creator)
                .template(template)
                .build();

        OccasionPage saved = occasionPageRepository.save(page);
        return PageResponse.fromEntity(saved, baseUrl, 0L);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse getPageById(Long id) {
        OccasionPage page = findPageOrThrow(id);
        long viewCount = pageViewRepository.countByOccasionPageId(id);
        return PageResponse.fromEntity(page, baseUrl, viewCount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PageResponse> getPagesByCreatorEmail(String creatorEmail) {
        List<OccasionPage> pages;
        if (creatorEmail == null || creatorEmail.isBlank()) {
            pages = occasionPageRepository.findAllByOrderByUpdatedAtDesc();
        } else {
            pages = occasionPageRepository.findByCreatorEmailOrderByUpdatedAtDesc(
                    creatorEmail.trim().toLowerCase(Locale.ROOT)
            );
        }

        return pages.stream()
                .map(page -> PageResponse.fromEntity(
                        page,
                        baseUrl,
                        pageViewRepository.countByOccasionPageId(page.getId())
                ))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PageResponse updatePage(Long id, UpdatePageRequest request) {
        OccasionPage page = findPageOrThrow(id);

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            page.setTitle(request.getTitle().trim());
        }
        if (request.getOccasionType() != null && !request.getOccasionType().isBlank()) {
            page.setOccasionType(request.getOccasionType().trim().toUpperCase(Locale.ROOT));
        }
        if (request.getRecipientName() != null && !request.getRecipientName().isBlank()) {
            page.setRecipientName(request.getRecipientName().trim());
        }
        if (request.getSenderName() != null) {
            page.setSenderName(request.getSenderName().trim());
        }
        if (request.getMessage() != null && !request.getMessage().isBlank()) {
            page.setMessage(request.getMessage().trim());
        }
        if (request.getEventDate() != null) {
            page.setEventDate(request.getEventDate());
        }
        if (request.getLanguage() != null && !request.getLanguage().isBlank()) {
            page.setLanguage(request.getLanguage().trim().toUpperCase(Locale.ROOT));
        }
        if (request.getTemplateCode() != null && !request.getTemplateCode().isBlank()) {
            Template template = resolveActiveTemplate(request.getTemplateCode());
            page.setTemplate(template);
        }

        OccasionPage updated = occasionPageRepository.save(page);
        long viewCount = pageViewRepository.countByOccasionPageId(id);
        return PageResponse.fromEntity(updated, baseUrl, viewCount);
    }

    @Override
    @Transactional
    public PageResponse publishPage(Long id) {
        OccasionPage page = findPageOrThrow(id);

        page.setStatus("PUBLISHED");
        if (page.getPublishedAt() == null) {
            page.setPublishedAt(LocalDateTime.now());
        }

        String qrCodeUrl = qrCodeService.generateAndSaveQrCode(page.getSlug());
        page.setQrCodeUrl(qrCodeUrl);

        OccasionPage published = occasionPageRepository.save(page);
        long viewCount = pageViewRepository.countByOccasionPageId(id);
        return PageResponse.fromEntity(published, baseUrl, viewCount);
    }

    @Override
    @Transactional
    public PageResponse unpublishPage(Long id) {
        OccasionPage page = findPageOrThrow(id);
        page.setStatus("DRAFT");

        OccasionPage unpublished = occasionPageRepository.save(page);
        long viewCount = pageViewRepository.countByOccasionPageId(id);
        return PageResponse.fromEntity(unpublished, baseUrl, viewCount);
    }

    @Override
    @Transactional
    public PageResponse duplicatePage(Long id) {
        OccasionPage source = findPageOrThrow(id);

        String duplicatedTitle = source.getTitle() + " (Copy)";
        if (duplicatedTitle.length() > 150) {
            duplicatedTitle = duplicatedTitle.substring(0, 150);
        }

        String newSlug = generateUniqueSlug(source.getTitle(), source.getRecipientName());

        OccasionPage copy = OccasionPage.builder()
                .slug(newSlug)
                .title(duplicatedTitle)
                .occasionType(source.getOccasionType())
                .recipientName(source.getRecipientName())
                .senderName(source.getSenderName())
                .message(source.getMessage())
                .eventDate(source.getEventDate())
                .language(source.getLanguage())
                .status("DRAFT")
                .creator(source.getCreator())
                .template(source.getTemplate())
                .build();

        OccasionPage savedCopy = occasionPageRepository.save(copy);
        mediaService.copyMediaForPage(source, savedCopy);
        OccasionPage finalCopy = occasionPageRepository.save(savedCopy);

        return PageResponse.fromEntity(finalCopy, baseUrl, 0L);
    }

    @Override
    @Transactional
    public void deletePage(Long id) {
        OccasionPage page = findPageOrThrow(id);

        mediaService.deleteAllMediaFilesForPage(id);
        qrCodeService.deleteQrCode(page.getSlug());
        occasionPageRepository.delete(page);
    }

    @Override
    @Transactional
    public OccasionPage getPublishedPageForView(String slug, String viewerIp, String userAgent, String referrer) {
        OccasionPage page = occasionPageRepository.findBySlugAndStatus(slug, "PUBLISHED")
                .orElseThrow(() -> new IllegalArgumentException("Published occasion page not found for slug: " + slug));

        PageView view = PageView.builder()
                .occasionPage(page)
                .viewerIp(truncate(viewerIp, 64))
                .userAgent(truncate(userAgent, 500))
                .referrer(truncate(referrer, 500))
                .build();
        pageViewRepository.save(view);

        page.getMediaItems().size();
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Template> getActiveTemplates() {
        return templateRepository.findByActiveTrue();
    }

    private OccasionPage findPageOrThrow(Long id) {
        return occasionPageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Occasion page not found with id: " + id));
    }

    private Template resolveActiveTemplate(String templateCode) {
        Template template = templateRepository.findByCode(templateCode.trim())
                .orElseThrow(() -> new IllegalArgumentException("Template not found with code: " + templateCode));

        if (!template.isActive()) {
            throw new IllegalArgumentException("Template is inactive: " + templateCode);
        }
        return template;
    }

    private String generateUniqueSlug(String title, String recipientName) {
        String rawBase = (title != null && !title.isBlank()) ? title : recipientName;
        String normalized = Normalizer.normalize(rawBase, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        if (normalized.isEmpty()) {
            normalized = "occasion";
        }
        if (normalized.length() > 80) {
            normalized = normalized.substring(0, 80).replaceAll("-+$", "");
        }

        String candidate;
        do {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
            candidate = normalized + "-" + suffix;
        } while (occasionPageRepository.existsBySlug(candidate));

        return candidate;
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}