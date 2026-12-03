package com.occasion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class CreatePageRequest {

    @NotBlank(message = "Creator name is required")
    @Size(max = 100, message = "Creator name must not exceed 100 characters")
    private String creatorName;

    @NotBlank(message = "Creator email is required")
    @Email(message = "Invalid creator email format")
    @Size(max = 150, message = "Creator email must not exceed 150 characters")
    private String creatorEmail;

    @NotBlank(message = "Page title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @NotBlank(message = "Occasion type is required")
    @Pattern(regexp = "^(BIRTHDAY|ANNIVERSARY)$", message = "Occasion type must be BIRTHDAY or ANNIVERSARY")
    private String occasionType;

    @NotBlank(message = "Recipient name is required")
    @Size(max = 100, message = "Recipient name must not exceed 100 characters")
    private String recipientName;

    @Size(max = 100, message = "Sender name must not exceed 100 characters")
    private String senderName;

    @NotBlank(message = "Occasion message is required")
    private String message;

    private LocalDate eventDate;

    @Pattern(regexp = "^(EN|HI|HINGLISH)$", message = "Language must be EN, HI, or HINGLISH")
    private String language;

    @NotBlank(message = "Template code is required")
    @Size(max = 50, message = "Template code must not exceed 50 characters")
    private String templateCode;
}