package com.ginotamaca.projects.expensetracker.dto.response;

import com.ginotamaca.projects.expensetracker.domain.enums.ImageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Response DTO for expense image data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseImageResponse {

    private String id;
    private String expenseId;
    private String s3Key;
    private String url;
    private String contentType;
    private Long sizeBytes;
    private ImageType imageType;
    private Instant uploadedAt;
}

