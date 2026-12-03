package com.occasion.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "occasion_pages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OccasionPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "occasion_type", nullable = false, length = 30)
    private String occasionType;

    @Column(name = "recipient_name", nullable = false, length = 100)
    private String recipientName;

    @Column(name = "sender_name", length = 100)
    private String senderName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(name = "event_date")
    private LocalDate eventDate;

    @Builder.Default
    @Column(nullable = false, length = 20)
    private String language = "EN";

    @Builder.Default
    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    @Column(name = "qr_code_url", length = 255)
    private String qrCodeUrl;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private Creator creator;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    private Template template;

    @Builder.Default
    @OneToMany(mappedBy = "occasionPage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<Media> mediaItems = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "occasionPage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PageView> pageViews = new ArrayList<>();

    public void addMedia(Media media) {
        mediaItems.add(media);
        media.setOccasionPage(this);
    }

    public void removeMedia(Media media) {
        mediaItems.remove(media);
        media.setOccasionPage(null);
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}