package com.occasion.controller;

import com.occasion.dto.CreatePageRequest;
import com.occasion.dto.MediaResponse;
import com.occasion.dto.PageResponse;
import com.occasion.dto.UpdatePageRequest;
import com.occasion.service.MediaService;
import com.occasion.service.PageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/pages")
@RequiredArgsConstructor
public class PageApiController {

    private final PageService pageService;
    private final MediaService mediaService;

    @PostMapping
    public ResponseEntity<PageResponse> createPage(@Valid @RequestBody CreatePageRequest request) {
        PageResponse created = pageService.createPage(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<PageResponse>> getPages(
            @RequestParam(required = false) String creatorEmail) {
        return ResponseEntity.ok(pageService.getPagesByCreatorEmail(creatorEmail));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PageResponse> getPageById(@PathVariable Long id) {
        return ResponseEntity.ok(pageService.getPageById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PageResponse> updatePage(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePageRequest request) {
        return ResponseEntity.ok(pageService.updatePage(id, request));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<PageResponse> publishPage(@PathVariable Long id) {
        return ResponseEntity.ok(pageService.publishPage(id));
    }

    @PostMapping("/{id}/unpublish")
    public ResponseEntity<PageResponse> unpublishPage(@PathVariable Long id) {
        return ResponseEntity.ok(pageService.unpublishPage(id));
    }

    @PostMapping("/{id}/duplicate")
    public ResponseEntity<PageResponse> duplicatePage(@PathVariable Long id) {
        PageResponse duplicated = pageService.duplicatePage(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(duplicated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePage(@PathVariable Long id) {
        pageService.deletePage(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/media")
    public ResponseEntity<List<MediaResponse>> getPageMedia(@PathVariable Long id) {
        return ResponseEntity.ok(mediaService.getMediaByPageId(id));
    }

    @PostMapping(value = "/{id}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponse> uploadMedia(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "caption", required = false) String caption) {
        MediaResponse uploaded = mediaService.uploadMedia(id, file, caption);
        return ResponseEntity.status(HttpStatus.CREATED).body(uploaded);
    }

    @DeleteMapping("/{id}/media/{mediaId}")
    public ResponseEntity<Void> deleteMedia(
            @PathVariable Long id,
            @PathVariable Long mediaId) {
        mediaService.deleteMedia(id, mediaId);
        return ResponseEntity.noContent().build();
    }
}