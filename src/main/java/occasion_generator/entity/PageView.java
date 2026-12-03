package occasion_generator.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "page_views")
public class PageView {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "occasion_page_id", nullable = false)
    private OccasionPage occasionPage;

    @Column(nullable = false)
    private LocalDateTime viewedAt;

    protected PageView() { }

    public PageView(OccasionPage occasionPage) {
        this.occasionPage = occasionPage;
        this.viewedAt = LocalDateTime.now();
    }
}
