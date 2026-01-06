package com.ginotamaca.projects.expensetracker.controller;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import com.ginotamaca.projects.expensetracker.domain.entity.User;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.repository.ExpenseImageRepository;
import com.ginotamaca.projects.expensetracker.repository.ExpenseRepository;
import com.ginotamaca.projects.expensetracker.repository.UserRepository;
import com.ginotamaca.projects.expensetracker.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for image upload functionality.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ExpenseImageUploadIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ExpenseImageRepository expenseImageRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private User otherUser;
    private Expense testExpense;
    private String authToken;

    @BeforeEach
    void setUp() {
        expenseImageRepository.deleteAll();
        expenseRepository.deleteAll();
        userRepository.deleteAll();

        // Create test user
        testUser = User.builder()
                .id(UUID.randomUUID().toString())
                .username("testuser")
                .email("test@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .build();
        userRepository.save(testUser);

        // Create another user
        otherUser = User.builder()
                .id(UUID.randomUUID().toString())
                .username("otheruser")
                .email("other@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .build();
        userRepository.save(otherUser);

        // Create test expense
        testExpense = Expense.builder()
                .id(UUID.randomUUID().toString())
                .userId(testUser.getId())
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .category(Category.FOOD)
                .description("Test expense")
                .expenseDate(LocalDate.now())
                .build();
        expenseRepository.save(testExpense);

        // Generate JWT token
        authToken = jwtService.generateToken(testUser.getId(), testUser.getUsername());
    }

    @Test
    @DisplayName("Should upload JPEG image successfully")
    void shouldUploadJpegImageSuccessfully() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", testExpense.getId())
                        .file(file)
                        .param("imageType", "RECEIPT")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.expenseId", is(testExpense.getId())))
                .andExpect(jsonPath("$.s3Key", containsString("receipts/")))
                .andExpect(jsonPath("$.s3Key", containsString(testUser.getId())))
                .andExpect(jsonPath("$.url", notNullValue()))
                .andExpect(jsonPath("$.contentType", is("image/jpeg")))
                .andExpect(jsonPath("$.sizeBytes", notNullValue()))
                .andExpect(jsonPath("$.imageType", is("RECEIPT")))
                .andExpect(jsonPath("$.uploadedAt", notNullValue()));
    }

    @Test
    @DisplayName("Should upload PNG image successfully")
    void shouldUploadPngImageSuccessfully() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.png",
                MediaType.IMAGE_PNG_VALUE,
                "test image content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", testExpense.getId())
                        .file(file)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contentType", is("image/png")))
                .andExpect(jsonPath("$.imageType", is("RECEIPT"))); // default value
    }

    @Test
    @DisplayName("Should upload WebP image successfully")
    void shouldUploadWebpImageSuccessfully() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.webp",
                "image/webp",
                "test image content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", testExpense.getId())
                        .file(file)
                        .param("imageType", "OTHER")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contentType", is("image/webp")))
                .andExpect(jsonPath("$.imageType", is("OTHER")));
    }

    @Test
    @DisplayName("Should return 400 for invalid file type")
    void shouldReturn400ForInvalidFileType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "test pdf content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", testExpense.getId())
                        .file(file)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Invalid file type")));
    }

    @Test
    @DisplayName("Should return 400 for empty file")
    void shouldReturn400ForEmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[0]
        );

        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", testExpense.getId())
                        .file(file)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("empty")));
    }

    @Test
    @DisplayName("Should return 400 for oversized file")
    void shouldReturn400ForOversizedFile() throws Exception {
        // Create a file larger than 10MB
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                largeContent
        );

        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", testExpense.getId())
                        .file(file)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("size")));
    }

    @Test
    @DisplayName("Should return 404 for non-existent expense")
    void shouldReturn404ForNonExistentExpense() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content".getBytes()
        );

        String nonExistentId = UUID.randomUUID().toString();

        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", nonExistentId)
                        .file(file)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 404 when uploading to another user's expense")
    void shouldReturn404WhenUploadingToAnotherUsersExpense() throws Exception {
        // Create expense for other user
        Expense otherExpense = Expense.builder()
                .id(UUID.randomUUID().toString())
                .userId(otherUser.getId())
                .amount(new BigDecimal("50.00"))
                .currency("USD")
                .category(Category.TRANSPORTATION)
                .description("Other user's expense")
                .expenseDate(LocalDate.now())
                .build();
        expenseRepository.save(otherExpense);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content".getBytes()
        );

        // Try to upload to other user's expense with testUser's token
        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", otherExpense.getId())
                        .file(file)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 403 without authentication")
    void shouldReturn403WithoutAuthentication() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/expenses/{expenseId}/images", testExpense.getId())
                        .file(file))
                .andExpect(status().isForbidden());
    }
}

