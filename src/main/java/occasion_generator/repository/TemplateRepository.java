package occasion_generator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import occasion_generator.entity.Template;

public interface TemplateRepository extends JpaRepository<Template, String> { }
