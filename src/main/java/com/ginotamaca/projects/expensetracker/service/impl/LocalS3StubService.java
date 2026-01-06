package com.ginotamaca.projects.expensetracker.service.impl;

import com.ginotamaca.projects.expensetracker.service.S3Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

import java.io.InputStream;

/**
 * Local stub implementation of S3Service.
 * Returns placeholder URLs for development/testing purposes.
 *
 * This service is used when the AwsS3Service is not available (e.g., in tests or
 * when S3 is disabled via configuration).
 */
@Service
@Slf4j
@ConditionalOnMissingBean(name = "awsS3Service")
public class LocalS3StubService implements S3Service {

    private static final String PLACEHOLDER_BASE_URL = "https://placeholder-s3.example.com";

    @Override
    public String uploadFile(InputStream inputStream, String contentType, String s3Key, long sizeBytes) {
        log.debug("Simulating file upload to S3 - key: {}, contentType: {}, size: {} bytes",
                s3Key, contentType, sizeBytes);
        log.info("Placeholder: Would upload file with key: {}", s3Key);
        return PLACEHOLDER_BASE_URL + "/" + s3Key;
    }

    @Override
    public String getPresignedUrl(String key) {
        log.debug("Generating placeholder pre-signed URL for key: {}", key);
        return PLACEHOLDER_BASE_URL + "/download/" + key + "?placeholder=true";
    }

    @Override
    public String getUploadUrl(String key, String contentType) {
        log.debug("Generating placeholder upload URL for key: {}, contentType: {}", key, contentType);
        return PLACEHOLDER_BASE_URL + "/upload/" + key + "?contentType=" + contentType + "&placeholder=true";
    }

    @Override
    public void deleteObject(String key) {
        log.debug("Simulating deletion of S3 object with key: {}", key);

        log.info("Placeholder: Would delete S3 object with key: {}", key);
    }
}

