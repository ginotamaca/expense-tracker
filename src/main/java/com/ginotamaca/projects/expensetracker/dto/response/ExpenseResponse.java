package com.ginotamaca.projects.expensetracker.dto.response;

import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for expense data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseResponse {

    private String id;
    private String userId;
    private BigDecimal amount;
    private String currency;
    private Category category;
    private String categoryDisplayName;
    private String description;
    private LocalDate expenseDate;
    private String paymentMethod;
    private Instant createdAt;
    private Instant updatedAt;
    private List<ExpenseItemResponse> items;
    private List<ExpenseImageResponse> images;
}

