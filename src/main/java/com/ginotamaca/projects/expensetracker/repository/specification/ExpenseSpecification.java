package com.ginotamaca.projects.expensetracker.repository.specification;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * JPA Specifications for filtering expenses.
 */
public final class ExpenseSpecification {

    private ExpenseSpecification() {
        // Utility class
    }


    public static Specification<Expense> hasCategory(Category category) {
        return (root, query, criteriaBuilder) -> {
            if (category == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("category"), category);
        };
    }

    public static Specification<Expense> hasDateFrom(LocalDate from) {
        return (root, query, criteriaBuilder) -> {
            if (from == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("expenseDate"), from);
        };
    }

    public static Specification<Expense> hasDateTo(LocalDate to) {
        return (root, query, criteriaBuilder) -> {
            if (to == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("expenseDate"), to);
        };
    }

    public static Specification<Expense> hasMinAmount(BigDecimal minAmount) {
        return (root, query, criteriaBuilder) -> {
            if (minAmount == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("amount"), minAmount);
        };
    }

    public static Specification<Expense> hasMaxAmount(BigDecimal maxAmount) {
        return (root, query, criteriaBuilder) -> {
            if (maxAmount == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("amount"), maxAmount);
        };
    }

    public static Specification<Expense> descriptionContains(String searchText) {
        return (root, query, criteriaBuilder) -> {
            if (searchText == null || searchText.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("description")),
                    "%" + searchText.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Expense> hasUserId(String userId) {
        return (root, query, criteriaBuilder) -> {
            if (userId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("userId"), userId);
        };
    }

    /**
     * Combines all filters into a single specification.
     */
    public static Specification<Expense> withFilters(
            LocalDate from,
            LocalDate to,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Category category,
            String searchText,
            String userId) {

        return Specification.where(hasDateFrom(from))
                .and(hasDateTo(to))
                .and(hasMinAmount(minAmount))
                .and(hasMaxAmount(maxAmount))
                .and(hasCategory(category))
                .and(descriptionContains(searchText))
                .and(hasUserId(userId));
    }
}
