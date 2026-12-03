package occasion_generator.controller.publicpage;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import occasion_generator.entity.OccasionPage;
import occasion_generator.service.page.PublicPageService;

@Controller
public class PublicPageController {
    private final PublicPageService publicPageService;
    public PublicPageController(PublicPageService publicPageService) { this.publicPageService = publicPageService; }

    @GetMapping("/p/{slug}")
    public String renderPublicPage(@PathVariable String slug, Model model) {
        OccasionPage page = publicPageService.viewPublishedPage(slug);
        model.addAttribute("page", page);
        return "occasion/" + page.getTemplateKey();
    }

    @GetMapping("/api/public/pages/{slug}")
    @ResponseBody
    public ResponseEntity<?> getPublicPageData(@PathVariable String slug) {
        OccasionPage page = publicPageService.viewPublishedPage(slug);
        return ResponseEntity.ok(java.util.Map.of(
            "slug", page.getSlug(), "title", page.getTitle(), "message", page.getMessage(),
            "template", page.getTemplateKey(), "language", page.getLanguage().name(),
            "images", page.getMedia().stream().map(m -> "/api/media/" + m.getId()).toList()
        ));
    }
}
