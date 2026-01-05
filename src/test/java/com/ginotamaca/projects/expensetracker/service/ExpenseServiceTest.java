package com.ginotamaca.projects.expensetracker.service;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseResponse;
import com.ginotamaca.projects.expensetracker.mapper.ExpenseMapper;
import com.ginotamaca.projects.expensetracker.repository.ExpenseRepository;
import com.ginotamaca.projects.expensetracker.service.impl.ExpenseServiceImpl;
import com.ginotamaca.projects.expensetracker.user.UserContextHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ExpenseService.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private ExpenseMapper expenseMapper;

    @Mock
    private S3Service s3Service;

    @Mock
    private UserContextHolder userContextHolder;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private CreateExpenseRequest createRequest;
    private Expense expense;
    private ExpenseResponse expenseResponse;

    @BeforeEach
    void setUp() {
        // Mock user context to return a test user ID
        when(userContextHolder.requireUserId()).thenReturn("test-user-id");

        createRequest = CreateExpenseRequest.builder()
                .amount(new BigDecimal("99.99"))
                .currency("USD")
                .category(Category.FOOD)
                .description("Lunch at restaurant")
                .expenseDate(LocalDate.now())
                .paymentMethod("CREDIT_CARD")
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();

        expense = Expense.builder()
                .id(UUID.randomUUID().toString())
                .amount(new BigDecimal("99.99"))
                .currency("USD")
                .category(Category.FOOD)
                .description("Lunch at restaurant")
                .expenseDate(LocalDate.now())
                .paymentMethod("CREDIT_CARD")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();

        expenseResponse = ExpenseResponse.builder()
                .id(expense.getId())
                .amount(expense.getAmount())
                .currency(expense.getCurrency())
                .category(expense.getCategory())
                .categoryDisplayName(expense.getCategory().getDisplayName())
                .description(expense.getDescription())
                .expenseDate(expense.getExpenseDate())
                .paymentMethod(expense.getPaymentMethod())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Should create expense successfully")
    void createExpense_Success() {
        // Given
        when(expenseMapper.toEntity(any(CreateExpenseRequest.class))).thenReturn(expense);
        when(expenseRepository.save(any(Expense.class))).thenReturn(expense);
        when(expenseMapper.toResponse(any(Expense.class))).thenReturn(expenseResponse);

        // When
        ExpenseResponse result = expenseService.createExpense(createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("99.99"));
        assertThat(result.getCurrency()).isEqualTo("USD");
        assertThat(result.getCategory()).isEqualTo(Category.FOOD);
        assertThat(result.getDescription()).isEqualTo("Lunch at restaurant");

        verify(expenseRepository, times(1)).save(any(Expense.class));
        verify(expenseMapper, times(1)).toEntity(any(CreateExpenseRequest.class));
        verify(expenseMapper, times(1)).toResponse(any(Expense.class));
    }

    @Test
    @DisplayName("Should create expense with correct category display name")
    void createExpense_CategoryDisplayName() {
        // Given
        when(expenseMapper.toEntity(any(CreateExpenseRequest.class))).thenReturn(expense);
        when(expenseRepository.save(any(Expense.class))).thenReturn(expense);
        when(expenseMapper.toResponse(any(Expense.class))).thenReturn(expenseResponse);

        // When
        ExpenseResponse result = expenseService.createExpense(createRequest);

        // Then
        assertThat(result.getCategoryDisplayName()).isEqualTo("Food & Dining");
    }

    @Test
    @DisplayName("Should save expense with generated UUID")
    void createExpense_GeneratesUUID() {
        // Given
        Expense savedExpense = Expense.builder()
                .amount(createRequest.getAmount())
                .currency(createRequest.getCurrency())
                .category(createRequest.getCategory())
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();

        when(expenseMapper.toEntity(any(CreateExpenseRequest.class))).thenReturn(savedExpense);
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> {
            Expense exp = invocation.getArgument(0);
            assertThat(exp.getId()).isNotNull();
            assertThat(exp.getId()).matches("[a-f0-9\\-]{36}");
            return exp;
        });
        when(expenseMapper.toResponse(any(Expense.class))).thenReturn(expenseResponse);

        // When
        expenseService.createExpense(createRequest);

        // Then
        verify(expenseRepository, times(1)).save(any(Expense.class));
    }
}
