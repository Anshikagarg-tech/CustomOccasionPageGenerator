package com.occasion.repository;

import com.occasion.entity.OccasionPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OccasionPageRepository extends JpaRepository<OccasionPage, Long> {

    Optional<OccasionPage> findBySlug(String slug);

    Optional<OccasionPage> findBySlugAndStatus(String slug, String status);

    boolean existsBySlug(String slug);

    List<OccasionPage> findByCreatorIdOrderByUpdatedAtDesc(Long creatorId);

    List<OccasionPage> findByCreatorEmailOrderByUpdatedAtDesc(String email);

    List<OccasionPage> findAllByOrderByUpdatedAtDesc();
}