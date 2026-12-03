package occasion_generator.service.page;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import occasion_generator.entity.OccasionPage;
import occasion_generator.entity.PageView;
import occasion_generator.repository.PageViewRepository;

@Service
public class PublicPageService {
    private final OccasionPageService pageService;
    private final PageViewRepository pageViewRepository;

    public PublicPageService(OccasionPageService pageService, PageViewRepository pageViewRepository) {
        this.pageService = pageService;
        this.pageViewRepository = pageViewRepository;
    }

    @Transactional
    public OccasionPage viewPublishedPage(String slug) {
        OccasionPage page = pageService.getPublishedBySlug(slug);
        pageViewRepository.save(new PageView(page));
        return page;
    }
}
