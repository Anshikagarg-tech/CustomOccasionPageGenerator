package occasion_generator.service.template;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import occasion_generator.dto.template.TemplateResponse;
import occasion_generator.entity.Template;
import occasion_generator.repository.TemplateRepository;

@Service
public class TemplateService implements ApplicationRunner {
    private final TemplateRepository repository;

    public TemplateService(TemplateRepository repository) { this.repository = repository; }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seed("romantic", "Romantic", "Soft rose tones, hearts and an intimate layout.", "/images/romantic-preview.svg");
        seed("premium", "Premium", "Elegant dark styling with gold accents.", "/images/premium-preview.svg");
        seed("colorful", "Colorful", "Bright celebratory colors and playful shapes.", "/images/colorful-preview.svg");
    }

    private void seed(String id, String name, String description, String preview) {
        if (!repository.existsById(id)) repository.save(new Template(id, name, description, preview));
    }

    @Transactional(readOnly = true)
    public List<TemplateResponse> getAllTemplates() {
        return repository.findAll().stream()
            .map(t -> new TemplateResponse(t.getId(), t.getName(), t.getDescription(), t.getPreviewImage()))
            .toList();
    }

    @Transactional(readOnly = true)
    public boolean isValid(String key) { return repository.existsById(key); }
}
