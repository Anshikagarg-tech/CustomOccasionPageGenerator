package com.occasion.repository;

import com.occasion.entity.Media;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MediaRepository extends JpaRepository<Media, Long> {

    List<Media> findByOccasionPageIdOrderByDisplayOrderAsc(Long pageId);

    long countByOccasionPageId(Long pageId);

    void deleteByOccasionPageId(Long pageId);
}