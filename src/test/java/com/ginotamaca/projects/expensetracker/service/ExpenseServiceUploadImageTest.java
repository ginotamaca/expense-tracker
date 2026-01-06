package com.ginotamaca.projects.expensetracker.service;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseImage;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.domain.enums.ImageType;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseImageResponse;
import com.ginotamaca.projects.expensetracker.exception.BadRequestException;
import com.ginotamaca.projects.expensetracker.exception.EntityNotFoundException;
import com.ginotamaca.projects.expensetracker.mapper.ExpenseImageMapper;
import com.ginotamaca.projects.expensetracker.mapper.ExpenseMapper;
import com.ginotamaca.projects.expensetracker.repository.ExpenseImageRepository;
import com.ginotamaca.projects.expensetracker.repository.ExpenseRepository;
import com.ginotamaca.projects.expensetracker.service.impl.ExpenseServiceImpl;
import com.ginotamaca.projects.expensetracker.user.UserContextHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ExpenseService uploadImage method.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceUploadImageTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private ExpenseImageRepository expenseImageRepository;

    @Mock
    private ExpenseMapper expenseMapper;

    @Mock
    private ExpenseImageMapper expenseImageMapper;

    @Mock
    private S3Service s3Service;

    @Mock
    private UserContextHolder userContextHolder;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private static final String USER_ID = UUID.randomUUID().toString();
    private static final String EXPENSE_ID = UUID.randomUUID().toString();
    private Expense testExpense;

    @BeforeEach
    void setUp() {
        testExpense = Expense.builder()
                .id(EXPENSE_ID)
                .userId(USER_ID)
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .category(Category.FOOD)
                .description("Test expense")
                .expenseDate(LocalDate.now())
                .build();
    }

    @Test
    @DisplayName("Should upload image successfully")
    void shouldUploadImageSuccessfully() throws IOException {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        when(userContextHolder.requireUserId()).thenReturn(USER_ID);
        when(expenseRepository.findByIdAndUserId(EXPENSE_ID, USER_ID)).thenReturn(Optional.of(testExpense));
        when(s3Service.uploadFile(any(InputStream.class), eq("image/jpeg"), anyString(), eq(12L)))
                .thenReturn("https://test-bucket.s3.us-east-1.amazonaws.com/receipts/test.jpg");

        ExpenseImage savedImage = ExpenseImage.builder()
                .id(UUID.randomUUID().toString())
                .expense(testExpense)
                .s3Key("receipts/test.jpg")
                .url("https://test-bucket.s3.us-east-1.amazonaws.com/receipts/test.jpg")
                .contentType("image/jpeg")
                .sizeBytes(12L)
                .imageType(ImageType.RECEIPT)
                .uploadedAt(Instant.now())
                .build();
        when(expenseImageRepository.save(any(ExpenseImage.class))).thenReturn(savedImage);

        ExpenseImageResponse expectedResponse = ExpenseImageResponse.builder()
                .id(savedImage.getId())
                .expenseId(EXPENSE_ID)
                .s3Key("receipts/test.jpg")
                .url("https://test-bucket.s3.us-east-1.amazonaws.com/receipts/test.jpg")
                .contentType("image/jpeg")
                .sizeBytes(12L)
                .imageType(ImageType.RECEIPT)
                .uploadedAt(savedImage.getUploadedAt())
                .build();
        when(expenseImageMapper.toResponse(savedImage)).thenReturn(expectedResponse);

        // When
        ExpenseImageResponse result = expenseService.uploadImage(EXPENSE_ID, file, ImageType.RECEIPT);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getExpenseId()).isEqualTo(EXPENSE_ID);
        assertThat(result.getContentType()).isEqualTo("image/jpeg");

        verify(s3Service).uploadFile(any(InputStream.class), eq("image/jpeg"), anyString(), eq(12L));
        verify(expenseImageRepository).save(any(ExpenseImage.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException for invalid content type")
    void shouldThrowBadRequestExceptionForInvalidContentType() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        when(userContextHolder.requireUserId()).thenReturn(USER_ID);

        // When/Then
        assertThatThrownBy(() -> expenseService.uploadImage(EXPENSE_ID, file, ImageType.RECEIPT))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid file type");

        verify(expenseRepository, never()).findByIdAndUserId(anyString(), anyString());
        verify(s3Service, never()).uploadFile(any(), anyString(), anyString(), anyLong());
    }

    @Test
    @DisplayName("Should throw BadRequestException for empty file")
    void shouldThrowBadRequestExceptionForEmptyFile() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.jpg",
                "image/jpeg",
                new byte[0]
        );

        when(userContextHolder.requireUserId()).thenReturn(USER_ID);

        // When/Then
        assertThatThrownBy(() -> expenseService.uploadImage(EXPENSE_ID, file, ImageType.RECEIPT))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("empty");

        verify(expenseRepository, never()).findByIdAndUserId(anyString(), anyString());
    }

    @Test
    @DisplayName("Should throw BadRequestException for oversized file")
    void shouldThrowBadRequestExceptionForOversizedFile() {
        // Given
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "large.jpg",
                "image/jpeg",
                largeContent
        );

        when(userContextHolder.requireUserId()).thenReturn(USER_ID);

        // When/Then
        assertThatThrownBy(() -> expenseService.uploadImage(EXPENSE_ID, file, ImageType.RECEIPT))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("size");

        verify(expenseRepository, never()).findByIdAndUserId(anyString(), anyString());
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException when expense not found")
    void shouldThrowEntityNotFoundExceptionWhenExpenseNotFound() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        when(userContextHolder.requireUserId()).thenReturn(USER_ID);
        when(expenseRepository.findByIdAndUserId(EXPENSE_ID, USER_ID)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> expenseService.uploadImage(EXPENSE_ID, file, ImageType.RECEIPT))
                .isInstanceOf(EntityNotFoundException.class);

        verify(s3Service, never()).uploadFile(any(), anyString(), anyString(), anyLong());
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException when user does not own expense")
    void shouldThrowEntityNotFoundExceptionWhenUserDoesNotOwnExpense() {
        // Given
        String otherUserId = UUID.randomUUID().toString();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        when(userContextHolder.requireUserId()).thenReturn(otherUserId);
        when(expenseRepository.findByIdAndUserId(EXPENSE_ID, otherUserId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> expenseService.uploadImage(EXPENSE_ID, file, ImageType.RECEIPT))
                .isInstanceOf(EntityNotFoundException.class);

        verify(s3Service, never()).uploadFile(any(), anyString(), anyString(), anyLong());
    }

    @Test
    @DisplayName("Should use default imageType when null")
    void shouldUseDefaultImageTypeWhenNull() throws IOException {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        when(userContextHolder.requireUserId()).thenReturn(USER_ID);
        when(expenseRepository.findByIdAndUserId(EXPENSE_ID, USER_ID)).thenReturn(Optional.of(testExpense));
        when(s3Service.uploadFile(any(InputStream.class), anyString(), anyString(), anyLong()))
                .thenReturn("https://test-bucket.s3.us-east-1.amazonaws.com/test.jpg");

        ArgumentCaptor<ExpenseImage> imageCaptor = ArgumentCaptor.forClass(ExpenseImage.class);
        ExpenseImage savedImage = ExpenseImage.builder()
                .id(UUID.randomUUID().toString())
                .expense(testExpense)
                .imageType(ImageType.RECEIPT)
                .build();
        when(expenseImageRepository.save(imageCaptor.capture())).thenReturn(savedImage);
        when(expenseImageMapper.toResponse(any())).thenReturn(ExpenseImageResponse.builder().build());

        // When
        expenseService.uploadImage(EXPENSE_ID, file, null);

        // Then
        assertThat(imageCaptor.getValue().getImageType()).isEqualTo(ImageType.RECEIPT);
    }

    @Test
    @DisplayName("Should generate correct S3 key format")
    void shouldGenerateCorrectS3KeyFormat() throws IOException {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "receipt.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        when(userContextHolder.requireUserId()).thenReturn(USER_ID);
        when(expenseRepository.findByIdAndUserId(EXPENSE_ID, USER_ID)).thenReturn(Optional.of(testExpense));

        ArgumentCaptor<String> s3KeyCaptor = ArgumentCaptor.forClass(String.class);
        when(s3Service.uploadFile(any(InputStream.class), anyString(), s3KeyCaptor.capture(), anyLong()))
                .thenReturn("https://test-bucket.s3.us-east-1.amazonaws.com/test.jpg");

        ExpenseImage savedImage = ExpenseImage.builder()
                .id(UUID.randomUUID().toString())
                .expense(testExpense)
                .build();
        when(expenseImageRepository.save(any())).thenReturn(savedImage);
        when(expenseImageMapper.toResponse(any())).thenReturn(ExpenseImageResponse.builder().build());

        // When
        expenseService.uploadImage(EXPENSE_ID, file, ImageType.RECEIPT);

        // Then
        String s3Key = s3KeyCaptor.getValue();
        assertThat(s3Key).startsWith("receipts/");
        assertThat(s3Key).contains(USER_ID);
        assertThat(s3Key).endsWith(".jpg");
    }
}

