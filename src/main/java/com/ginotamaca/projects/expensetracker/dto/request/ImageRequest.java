package com.ginotamaca.projects.expensetracker.dto.request;

import com.ginotamaca.projects.expensetracker.domain.enums.ImageType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for expense image metadata.
 * Note: Actual S3 upload is not implemented in this sprint.
 * TODO: Integrate with S3Service for actual file uploads.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageRequest {

    @Size(max = 512, message = "S3 key must be at most 512 characters")
    private String s3Key;

    @Size(max = 1024, message = "URL must be at most 1024 characters")
    private String url;

    @NotNull(message = "Image type is required")
    @Builder.Default
    private ImageType type = ImageType.RECEIPT;
}

