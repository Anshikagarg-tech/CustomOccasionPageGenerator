package com.occasion.service;

import com.occasion.dto.CreatePageRequest;
import com.occasion.dto.PageResponse;
import com.occasion.dto.UpdatePageRequest;
import com.occasion.entity.OccasionPage;
import com.occasion.entity.Template;

import java.util.List;

public interface PageService {

    PageResponse createPage(CreatePageRequest request);

    PageResponse getPageById(Long id);

    List<PageResponse> getPagesByCreatorEmail(String creatorEmail);

    PageResponse updatePage(Long id, UpdatePageRequest request);

    PageResponse publishPage(Long id);

    PageResponse unpublishPage(Long id);

    PageResponse duplicatePage(Long id);

    void deletePage(Long id);

    OccasionPage getPublishedPageForView(String slug, String viewerIp, String userAgent, String referrer);

    List<Template> getActiveTemplates();
}