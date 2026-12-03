package occasion_generator.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "occasion_pages", uniqueConstraints = @UniqueConstraint(columnNames = "slug"))
public class OccasionPage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String slug;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 5000)
    private String message;

    @Column(nullable = false, length = 30)
    private String templateKey = "romantic";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CopyLanguage language = CopyLanguage.ENGLISH;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PageStatus status = PageStatus.DRAFT;

    @Column(length = 100)
    private String creatorName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;

    @OneToMany(mappedBy = "occasionPage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("uploadedAt ASC")
    private List<Media> media = new ArrayList<>();

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addMedia(Media item) {
        media.add(item);
        item.setOccasionPage(this);
    }

    public void removeMedia(Media item) {
        media.remove(item);
        item.setOccasionPage(null);
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTemplateKey() { return templateKey; }
    public void setTemplateKey(String templateKey) { this.templateKey = templateKey; }
    public CopyLanguage getLanguage() { return language; }
    public void setLanguage(CopyLanguage language) { this.language = language; }
    public PageStatus getStatus() { return status; }
    public void setStatus(PageStatus status) { this.status = status; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public List<Media> getMedia() { return media; }
}
