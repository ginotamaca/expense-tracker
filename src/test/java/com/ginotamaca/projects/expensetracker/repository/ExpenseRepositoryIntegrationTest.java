package com.ginotamaca.projects.expensetracker.repository;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import com.ginotamaca.projects.expensetracker.domain.entity.User;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.repository.specification.ExpenseSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for ExpenseRepository using H2 in-memory database.
 */
@DataJpaTest
@ActiveProfiles("test")
class ExpenseRepositoryIntegrationTest {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Expense expense1;
    private Expense expense2;
    private Expense expense3;
    private User testUser;

    @BeforeEach
    void setUp() {
        expenseRepository.deleteAll();

        // Create a test user for foreign key constraint
        testUser = User.builder()
                .username("testuser")
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .build();
        entityManager.persist(testUser);
        entityManager.flush();

        expense1 = Expense.builder()
                .id(UUID.randomUUID().toString())
                .userId(testUser.getId())
                .amount(new BigDecimal("50.00"))
                .currency("USD")
                .category(Category.FOOD)
                .description("Grocery shopping")
                .expenseDate(LocalDate.now().minusDays(1))
                .paymentMethod("CASH")
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();

        expense2 = Expense.builder()
                .id(UUID.randomUUID().toString())
                .userId(testUser.getId())
                .amount(new BigDecimal("150.00"))
                .currency("USD")
                .category(Category.TRANSPORTATION)
                .description("Monthly gas")
                .expenseDate(LocalDate.now())
                .paymentMethod("CREDIT_CARD")
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();

        expense3 = Expense.builder()
                .id(UUID.randomUUID().toString())
                .userId(testUser.getId())
                .amount(new BigDecimal("25.00"))
                .currency("EUR")
                .category(Category.FOOD)
                .description("Coffee and snacks")
                .expenseDate(LocalDate.now().minusDays(7))
                .paymentMethod("DEBIT_CARD")
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();

        expenseRepository.save(expense1);
        expenseRepository.save(expense2);
        expenseRepository.save(expense3);
    }

    @Test
    @DisplayName("Should save and retrieve expense by ID")
    void findById_Success() {
        // When
        Optional<Expense> found = expenseRepository.findById(expense1.getId());

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(found.get().getCategory()).isEqualTo(Category.FOOD);
    }

    @Test
    @DisplayName("Should return empty when expense not found")
    void findById_NotFound() {
        // When
        Optional<Expense> found = expenseRepository.findById(UUID.randomUUID().toString());

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should filter expenses by category")
    void findAll_FilterByCategory() {
        // Given
        Specification<Expense> spec = ExpenseSpecification.hasCategory(Category.FOOD);

        // When
        Page<Expense> result = expenseRepository.findAll(spec, PageRequest.of(0, 10));

        // Then
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent())
                .allMatch(e -> e.getCategory() == Category.FOOD);
    }

    @Test
    @DisplayName("Should filter expenses by date range")
    void findAll_FilterByDateRange() {
        // Given
        Specification<Expense> spec = ExpenseSpecification.withFilters(
                LocalDate.now().minusDays(2),
                LocalDate.now(),
                null, null, null, null, null);

        // When
        Page<Expense> result = expenseRepository.findAll(spec, PageRequest.of(0, 10));

        // Then
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should filter expenses by amount range")
    void findAll_FilterByAmountRange() {
        // Given
        Specification<Expense> spec = ExpenseSpecification.withFilters(
                null, null,
                new BigDecimal("30.00"),
                new BigDecimal("100.00"),
                null, null, null);

        // When
        Page<Expense> result = expenseRepository.findAll(spec, PageRequest.of(0, 10));

        // Then
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getAmount())
                .isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("Should search expenses by description")
    void findAll_SearchByDescription() {
        // Given
        Specification<Expense> spec = ExpenseSpecification.descriptionContains("gas");

        // When
        Page<Expense> result = expenseRepository.findAll(spec, PageRequest.of(0, 10));

        // Then
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getDescription()).contains("gas");
    }

    @Test
    @DisplayName("Should return paginated results")
    void findAll_Pagination() {
        // When
        Page<Expense> page1 = expenseRepository.findAll(
                PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "amount")));
        Page<Expense> page2 = expenseRepository.findAll(
                PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "amount")));

        // Then
        assertThat(page1.getContent()).hasSize(2);
        assertThat(page1.getTotalElements()).isEqualTo(3);
        assertThat(page1.getTotalPages()).isEqualTo(2);
        assertThat(page2.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Should delete expense")
    void deleteExpense_Success() {
        // When
        expenseRepository.deleteById(expense1.getId());

        // Then
        assertThat(expenseRepository.findById(expense1.getId())).isEmpty();
        assertThat(expenseRepository.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should combine multiple filters")
    void findAll_CombinedFilters() {
        // Given
        Specification<Expense> spec = ExpenseSpecification.withFilters(
                LocalDate.now().minusDays(10),
                LocalDate.now(),
                new BigDecimal("20.00"),
                new BigDecimal("60.00"),
                Category.FOOD,
                null, null);

        // When
        Page<Expense> result = expenseRepository.findAll(spec, PageRequest.of(0, 10));

        // Then
        assertThat(result.getTotalElements()).isEqualTo(2);
    }
}

