package occasion_generator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import occasion_generator.entity.PageView;

public interface PageViewRepository extends JpaRepository<PageView, Long> { }
