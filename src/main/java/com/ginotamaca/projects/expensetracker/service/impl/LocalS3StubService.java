package com.ginotamaca.projects.expensetracker.service.impl;

import com.ginotamaca.projects.expensetracker.service.S3Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Local stub implementation of S3Service.
 * Returns placeholder URLs for development/testing purposes.
 *
 * TODO: Replace with actual AWS S3 implementation.
 * Implementation should:
 * - Use AWS SDK v2 for S3 operations
 * - Configure S3Client with proper credentials (IAM role or access keys)
 * - Handle S3 bucket configuration via application properties
 * - Implement proper error handling for S3 operations
 * - Add support for multipart uploads for large files
 * - Configure proper CORS settings on S3 bucket for direct browser uploads
 */
@Service
@Slf4j
public class LocalS3StubService implements S3Service {

    private static final String PLACEHOLDER_BASE_URL = "https://placeholder-s3.example.com";

    @Override
    public String getPresignedUrl(String key) {
        log.debug("Generating placeholder pre-signed URL for key: {}", key);
        // TODO: Implement actual S3 pre-signed URL generation
        // Example with AWS SDK v2:
        // GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
        //     .signatureDuration(Duration.ofMinutes(60))
        //     .getObjectRequest(b -> b.bucket(bucketName).key(key))
        //     .build();
        // return s3Presigner.presignGetObject(presignRequest).url().toString();

        return PLACEHOLDER_BASE_URL + "/download/" + key + "?placeholder=true";
    }

    @Override
    public String getUploadUrl(String key, String contentType) {
        log.debug("Generating placeholder upload URL for key: {}, contentType: {}", key, contentType);
        // TODO: Implement actual S3 pre-signed upload URL generation
        // Example with AWS SDK v2:
        // PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
        //     .signatureDuration(Duration.ofMinutes(15))
        //     .putObjectRequest(b -> b.bucket(bucketName).key(key).contentType(contentType))
        //     .build();
        // return s3Presigner.presignPutObject(presignRequest).url().toString();

        return PLACEHOLDER_BASE_URL + "/upload/" + key + "?contentType=" + contentType + "&placeholder=true";
    }

    @Override
    public void deleteObject(String key) {
        log.debug("Simulating deletion of S3 object with key: {}", key);
        // TODO: Implement actual S3 object deletion
        // Example with AWS SDK v2:
        // s3Client.deleteObject(DeleteObjectRequest.builder()
        //     .bucket(bucketName)
        //     .key(key)
        //     .build());

        log.info("Placeholder: Would delete S3 object with key: {}", key);
    }
}

