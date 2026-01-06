package com.ginotamaca.projects.expensetracker.service.impl;

import com.ginotamaca.projects.expensetracker.service.S3Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;

/**
 * AWS S3 implementation of S3Service using AWS SDK v2.
 * Handles file uploads, deletions, and URL generation for S3 objects.
 *
 * This service is only loaded when the 'app.s3.enabled' property is set to true.
 * In test environments, the TestS3Config provides a stub implementation instead.
 */
@Service
@Primary
@Slf4j
@ConditionalOnProperty(name = "app.s3.enabled", havingValue = "true", matchIfMissing = false)
public class AwsS3Service implements S3Service {

    private final S3Client s3Client;
    private final String bucketName;
    private final String region;

    public AwsS3Service(
            @Value("${app.s3.bucket-name}") String bucketName,
            @Value("${app.s3.region}") String region,
            @Value("${app.s3.access-key}") String accessKey,
            @Value("${app.s3.secret-key}") String secretKey) {

        this.bucketName = bucketName;
        this.region = region;

        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .build();

        log.info("Initialized AWS S3 Service with bucket: {} in region: {}", bucketName, region);
    }

    @Override
    public String uploadFile(InputStream inputStream, String contentType, String s3Key, long sizeBytes) {
        log.debug("Uploading file to S3 - bucket: {}, key: {}, contentType: {}, size: {} bytes",
                bucketName, s3Key, contentType, sizeBytes);

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .contentType(contentType)
                    .contentLength(sizeBytes)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, sizeBytes));

            String url = generateS3Url(s3Key);
            log.info("Successfully uploaded file to S3: {}", url);
            return url;

        } catch (Exception e) {
            log.error("Failed to upload file to S3 - bucket: {}, key: {}", bucketName, s3Key, e);
            throw new RuntimeException("Failed to upload file to S3: " + e.getMessage(), e);
        }
    }

    @Override
    public String getPresignedUrl(String key) {
        log.debug("Generating S3 URL for key: {}", key);
        // For now, return the direct S3 URL
        // TODO: Implement pre-signed URL generation for private buckets
        return generateS3Url(key);
    }

    @Override
    public String getUploadUrl(String key, String contentType) {
        log.debug("Generating upload URL for key: {}, contentType: {}", key, contentType);
        // TODO: Implement pre-signed upload URL for client-side uploads (US-2)
        return generateS3Url(key);
    }

    @Override
    public void deleteObject(String key) {
        log.debug("Deleting S3 object - bucket: {}, key: {}", bucketName, key);

        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(deleteRequest);
            log.info("Successfully deleted S3 object: {}", key);

        } catch (Exception e) {
            log.error("Failed to delete S3 object - bucket: {}, key: {}", bucketName, key, e);
            throw new RuntimeException("Failed to delete S3 object: " + e.getMessage(), e);
        }
    }

    /**
     * Generate the public S3 URL for an object.
     *
     * @param key the S3 object key
     * @return the S3 URL
     */
    private String generateS3Url(String key) {
        return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
    }
}

