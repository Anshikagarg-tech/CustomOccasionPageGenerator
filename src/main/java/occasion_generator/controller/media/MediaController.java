package occasion_generator.controller.media;

import java.io.IOException;
import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import occasion_generator.dto.media.MediaResponse;
import occasion_generator.entity.Media;
import occasion_generator.service.media.MediaService;

@RestController
@RequestMapping("/api")
public class MediaController {
    private final MediaService mediaService;
    public MediaController(MediaService mediaService) { this.mediaService = mediaService; }

    @PostMapping(value = "/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponse> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.status(201).body(mediaService.upload(file, null));
    }

    @PostMapping(value = "/pages/{pageId}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponse> uploadForPage(@PathVariable Long pageId,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.status(201).body(mediaService.upload(file, pageId));
    }

    @GetMapping("/media/{id}")
    public ResponseEntity<Resource> getMedia(@PathVariable Long id) throws IOException {
        Media media = mediaService.getById(id);
        Resource resource = new UrlResource(Path.of(media.getFilePath()).toUri());
        if (!resource.exists() || !resource.isReadable()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(media.getContentType()))
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename="" + media.getStoredFilename() + """)
            .body(resource);
    }
}
