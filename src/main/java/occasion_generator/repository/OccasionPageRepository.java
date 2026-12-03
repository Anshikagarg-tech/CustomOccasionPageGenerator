package occasion_generator.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import occasion_generator.entity.OccasionPage;
import occasion_generator.entity.PageStatus;

public interface OccasionPageRepository extends JpaRepository<OccasionPage, Long> {
    boolean existsBySlug(String slug);
    @EntityGraph(attributePaths = "media")
    Optional<OccasionPage> findBySlugAndStatus(String slug, PageStatus status);
}
