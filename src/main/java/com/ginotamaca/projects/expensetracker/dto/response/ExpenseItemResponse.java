package com.ginotamaca.projects.expensetracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for expense item data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseItemResponse {

    private String id;
    private String name;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
}

