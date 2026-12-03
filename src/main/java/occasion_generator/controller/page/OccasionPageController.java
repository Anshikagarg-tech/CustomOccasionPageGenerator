package occasion_generator.controller.page;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import occasion_generator.dto.page.CreatePageRequest;
import occasion_generator.dto.page.PageResponse;
import occasion_generator.dto.page.UpdatePageRequest;
import occasion_generator.service.page.OccasionPageService;

@RestController
@RequestMapping("/api/pages")
public class OccasionPageController {
    private final OccasionPageService pageService;
    public OccasionPageController(OccasionPageService pageService) { this.pageService = pageService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PageResponse create(@Valid @RequestBody CreatePageRequest request) { return pageService.create(request); }

    @PutMapping("/{id}")
    public PageResponse update(@PathVariable Long id, @Valid @RequestBody UpdatePageRequest request) {
        return pageService.update(id, request);
    }

    @PostMapping("/{id}/publish")
    public PageResponse publish(@PathVariable Long id) { return pageService.publish(id); }

    @PostMapping("/{id}/unpublish")
    public PageResponse unpublish(@PathVariable Long id) { return pageService.unpublish(id); }
}
