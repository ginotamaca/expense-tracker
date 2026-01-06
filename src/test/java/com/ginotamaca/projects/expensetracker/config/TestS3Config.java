package com.ginotamaca.projects.expensetracker.config;

import com.ginotamaca.projects.expensetracker.service.S3Service;
import com.ginotamaca.projects.expensetracker.service.impl.LocalS3StubService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Test configuration that provides a stub S3 service for testing.
 */
@TestConfiguration
public class TestS3Config {

    @Bean
    @Primary
    public S3Service s3Service() {
        return new LocalS3StubService();
    }
}

