package com.occasion.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePageRequest {

    @Size(min = 1, max = 150, message = "Title must be between 1 and 150 characters")
    private String title;

    @Pattern(regexp = "^(BIRTHDAY|ANNIVERSARY)$", message = "Occasion type must be BIRTHDAY or ANNIVERSARY")
    private String occasionType;

    @Size(min = 1, max = 100, message = "Recipient name must be between 1 and 100 characters")
    private String recipientName;

    @Size(max = 100, message = "Sender name must not exceed 100 characters")
    private String senderName;

    private String message;

    private LocalDate eventDate;

    @Pattern(regexp = "^(EN|HI|HINGLISH)$", message = "Language must be EN, HI, or HINGLISH")
    private String language;

    @Size(min = 1, max = 50, message = "Template code must be between 1 and 50 characters")
    private String templateCode;
}