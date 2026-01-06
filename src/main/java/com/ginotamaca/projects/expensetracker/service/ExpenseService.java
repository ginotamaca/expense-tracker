package com.ginotamaca.projects.expensetracker.service;

import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.domain.enums.ImageType;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.request.UpdateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseImageResponse;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Service interface for expense operations.
 */
public interface ExpenseService {

    /**
     * Create a new expense.
     *
     * @param request the expense creation request
     * @return the created expense response
     */
    ExpenseResponse createExpense(CreateExpenseRequest request);

    /**
     * Get an expense by ID.
     *
     * @param id the expense ID
     * @return the expense response
     */
    ExpenseResponse getExpenseById(String id);

    /**
     * List expenses with filtering and pagination.
     *
     * @param from date filter (from)
     * @param to date filter (to)
     * @param minAmount minimum amount filter
     * @param maxAmount maximum amount filter
     * @param category category filter
     * @param search text search in description
     * @param pageable pagination parameters
     * @return page of expense responses
     */
    Page<ExpenseResponse> listExpenses(
            LocalDate from,
            LocalDate to,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Category category,
            String search,
            Pageable pageable);

    /**
     * Update an expense (partial update).
     *
     * @param id the expense ID
     * @param request the update request
     * @return the updated expense response
     */
    ExpenseResponse updateExpense(String id, UpdateExpenseRequest request);

    /**
     * Delete an expense by ID.
     *
     * @param id the expense ID
     */
    void deleteExpense(String id);

    /**
     * Upload an image to an expense.
     *
     * @param expenseId the expense ID
     * @param file      the image file
     * @param imageType the type of image (RECEIPT, OTHER)
     * @return the uploaded image response
     */
    ExpenseImageResponse uploadImage(String expenseId, MultipartFile file, ImageType imageType);
}

