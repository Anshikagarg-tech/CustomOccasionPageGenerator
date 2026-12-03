package com.occasion.repository;

import com.occasion.entity.PageView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PageViewRepository extends JpaRepository<PageView, Long> {

    long countByOccasionPageId(Long pageId);

    List<PageView> findByOccasionPageIdOrderByViewedAtDesc(Long pageId);

    void deleteByOccasionPageId(Long pageId);
}