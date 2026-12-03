package com.occasion.service;

import com.occasion.dto.MediaResponse;
import com.occasion.entity.OccasionPage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaService {

    MediaResponse uploadMedia(Long pageId, MultipartFile file, String caption);

    List<MediaResponse> getMediaByPageId(Long pageId);

    void deleteMedia(Long pageId, Long mediaId);

    void copyMediaForPage(OccasionPage sourcePage, OccasionPage targetPage);

    void deleteAllMediaFilesForPage(Long pageId);
}