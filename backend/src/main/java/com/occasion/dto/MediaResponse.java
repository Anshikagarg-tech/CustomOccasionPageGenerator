package com.occasion.dto;

import com.occasion.entity.Media;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaResponse {

    private Long id;
    private String fileName;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private String fileUrl;
    private String caption;
    private Integer displayOrder;
    private LocalDateTime uploadedAt;

    public static MediaResponse fromEntity(Media media) {
        return MediaResponse.builder()
                .id(media.getId())
                .fileName(media.getFileName())
                .originalFileName(media.getOriginalFileName())
                .contentType(media.getContentType())
                .fileSize(media.getFileSize())
                .fileUrl(media.getFileUrl())
                .caption(media.getCaption())
                .displayOrder(media.getDisplayOrder())
                .uploadedAt(media.getUploadedAt())
                .build();
    }
}