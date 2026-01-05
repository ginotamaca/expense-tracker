package com.ginotamaca.projects.expensetracker.service;

/**
 * Service interface for S3 operations.
 * TODO: Implement actual S3 integration with AWS SDK.
 */
public interface S3Service {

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
     * @param key the S3 object key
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
