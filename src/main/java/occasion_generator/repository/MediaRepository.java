package occasion_generator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import occasion_generator.entity.Media;

public interface MediaRepository extends JpaRepository<Media, Long> { }
