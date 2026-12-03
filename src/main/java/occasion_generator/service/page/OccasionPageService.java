package occasion_generator.service.page;

import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import occasion_generator.dto.page.CreatePageRequest;
import occasion_generator.dto.page.PageResponse;
import occasion_generator.dto.page.UpdatePageRequest;
import occasion_generator.entity.CopyLanguage;
import occasion_generator.entity.OccasionPage;
import occasion_generator.entity.PageStatus;
import occasion_generator.repository.OccasionPageRepository;
import occasion_generator.service.template.TemplateService;

@Service
public class OccasionPageService {
    private final OccasionPageRepository repository;
    private final TemplateService templateService;
    private final String publicBaseUrl;

    public OccasionPageService(OccasionPageRepository repository, TemplateService templateService,
                               @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.repository = repository;
        this.templateService = templateService;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
    }

    @Transactional
    public PageResponse create(CreatePageRequest request) {
        if (repository.existsBySlug(request.slug())) throw new IllegalArgumentException("This page URL slug is already in use.");
        validateTemplate(request.templateKey());
        OccasionPage page = new OccasionPage();
        page.setSlug(request.slug());
        page.setTitle(request.title());
        page.setMessage(request.message());
        page.setTemplateKey(request.templateKey().toLowerCase(Locale.ROOT));
        page.setLanguage(request.language() == null ? CopyLanguage.ENGLISH : request.language());
        page.setCreatorName(request.creatorName());
        return toResponse(repository.save(page));
    }

    @Transactional
    public PageResponse update(Long id, UpdatePageRequest request) {
        OccasionPage page = getEntity(id);
        if (page.getStatus() == PageStatus.PUBLISHED) throw new IllegalArgumentException("Unpublish the page before editing it.");
        validateTemplate(request.templateKey());
        page.setTitle(request.title());
        page.setMessage(request.message());
        page.setTemplateKey(request.templateKey().toLowerCase(Locale.ROOT));
        page.setLanguage(request.language() == null ? CopyLanguage.ENGLISH : request.language());
        page.setCreatorName(request.creatorName());
        return toResponse(repository.save(page));
    }

    @Transactional
    public PageResponse publish(Long id) {
        OccasionPage page = getEntity(id);
        page.setStatus(PageStatus.PUBLISHED);
        page.setPublishedAt(LocalDateTime.now());
        return toResponse(repository.save(page));
    }

    @Transactional
    public PageResponse unpublish(Long id) {
        OccasionPage page = getEntity(id);
        page.setStatus(PageStatus.UNPUBLISHED);
        return toResponse(repository.save(page));
    }

    @Transactional(readOnly = true)
    public OccasionPage getPublishedBySlug(String slug) {
        return repository.findBySlugAndStatus(slug, PageStatus.PUBLISHED)
            .orElseThrow(() -> new IllegalArgumentException("Published occasion page not found."));
    }

    @Transactional(readOnly = true)
    public OccasionPage getEntity(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Occasion page not found."));
    }

    private void validateTemplate(String key) {
        if (key == null || !templateService.isValid(key.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Template must be romantic, premium or colorful.");
        }
    }

    private PageResponse toResponse(OccasionPage p) {
        return new PageResponse(p.getId(), p.getSlug(), p.getTitle(), p.getMessage(), p.getTemplateKey(),
            p.getLanguage(), p.getStatus(), p.getCreatorName(), publicBaseUrl + "/p/" + p.getSlug(),
            p.getCreatedAt(), p.getPublishedAt());
    }
}
