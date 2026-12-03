package occasion_generator.controller.template;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import occasion_generator.dto.template.TemplateResponse;
import occasion_generator.service.template.TemplateService;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {
    private final TemplateService templateService;
    public TemplateController(TemplateService templateService) { this.templateService = templateService; }
    @GetMapping
    public List<TemplateResponse> getTemplates() { return templateService.getAllTemplates(); }
}
