package com.ginotamaca.projects.expensetracker.service;

import java.io.InputStream;

/**
 * Service interface for S3 operations.
 */
public interface S3Service {

    /**
     * Upload a file to S3.
     *
     * @param inputStream the file input stream
     * @param contentType the content type of the file
     * @param s3Key       the S3 object key
     * @param sizeBytes   the file size in bytes
     * @return the S3 URL of the uploaded file
     */
    String uploadFile(InputStream inputStream, String contentType, String s3Key, long sizeBytes);

    /**
     * Generate a pre-signed URL for accessing an S3 object.
     *
     * @param key the S3 object key
     * @return the pre-signed URL
     */
    String getPresignedUrl(String key);

    /**
     * Generate an upload URL for uploading a file to S3.
     *
     * @param key         the S3 object key
     * @param contentType the content type of the file
     * @return the pre-signed upload URL
     */
    String getUploadUrl(String key, String contentType);

    /**
     * Delete an object from S3.
     *
     * @param key the S3 object key
     */
    void deleteObject(String key);
}
