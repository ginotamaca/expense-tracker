package com.ginotamaca.projects.expensetracker.service.impl;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseImage;
import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseItem;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.request.UpdateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseResponse;
import com.ginotamaca.projects.expensetracker.exception.EntityNotFoundException;
import com.ginotamaca.projects.expensetracker.mapper.ExpenseMapper;
import com.ginotamaca.projects.expensetracker.repository.ExpenseRepository;
import com.ginotamaca.projects.expensetracker.repository.specification.ExpenseSpecification;
import com.ginotamaca.projects.expensetracker.service.ExpenseService;
import com.ginotamaca.projects.expensetracker.service.S3Service;
import com.ginotamaca.projects.expensetracker.user.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Implementation of ExpenseService.
 * Handles business logic for expense operations.
 * TODO: Add authentication/authorization when JWT/Cognito is integrated.
 * TODO: Add analytics capabilities with QueryDSL/jOOQ for complex reporting.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final S3Service s3Service;
    private final UserContextHolder userContextHolder;

    @Override
    public ExpenseResponse createExpense(CreateExpenseRequest request) {
        log.debug("Creating expense with amount: {} {}", request.getAmount(), request.getCurrency());

        String userId = userContextHolder.requireUserId();

        Expense expense = expenseMapper.toEntity(request);
        expense.setUserId(userId);
        expense.setId(UUID.randomUUID().toString());

        // Process items
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            request.getItems().forEach(itemRequest -> {
                ExpenseItem item = expenseMapper.toItemEntity(itemRequest);
                item.setId(UUID.randomUUID().toString());
                expense.addItem(item);
            });
        }

        // Process images
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            request.getImages().forEach(imageRequest -> {
                ExpenseImage image = expenseMapper.toImageEntity(imageRequest);
                image.setId(UUID.randomUUID().toString());
                // Generate URL if not provided
                if (image.getUrl() == null && image.getS3Key() != null) {
                    image.setUrl(s3Service.getPresignedUrl(image.getS3Key()));
                }
                expense.addImage(image);
            });
        }

        Expense savedExpense = expenseRepository.save(expense);
        log.info("Created expense with ID: {}", savedExpense.getId());

        return expenseMapper.toResponse(savedExpense);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(String id) {
        log.debug("Fetching expense with ID: {}", id);

        String userId = userContextHolder.requireUserId();

        return expenseRepository.findByIdAndUserId(id, userId)
                .map(expenseMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Expense", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> listExpenses(
            LocalDate from,
            LocalDate to,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Category category,
            String search,
            Pageable pageable) {

        log.debug("Listing expenses with filters - from: {}, to: {}, minAmount: {}, maxAmount: {}, category: {}",
                from, to, minAmount, maxAmount, category);

        String userId = userContextHolder.requireUserId();

        Specification<Expense> spec = ExpenseSpecification.withFilters(
                from, to, minAmount, maxAmount, category, search, userId);

        return expenseRepository.findAll(spec, pageable)
                .map(expenseMapper::toResponse);
    }

    @Override
    public ExpenseResponse updateExpense(String id, UpdateExpenseRequest request) {
        log.debug("Updating expense with ID: {}", id);

        String userId = userContextHolder.requireUserId();

        Expense expense = expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Expense", id));

        // Update fields if provided
        if (request.getAmount() != null) {
            expense.setAmount(request.getAmount());
        }
        if (request.getCurrency() != null) {
            expense.setCurrency(request.getCurrency());
        }
        if (request.getCategory() != null) {
            expense.setCategory(request.getCategory());
        }
        if (request.getDescription() != null) {
            expense.setDescription(request.getDescription());
        }
        if (request.getExpenseDate() != null) {
            expense.setExpenseDate(request.getExpenseDate());
        }
        if (request.getPaymentMethod() != null) {
            expense.setPaymentMethod(request.getPaymentMethod());
        }

        // Update items if provided (replace all)
        if (request.getItems() != null) {
            expense.getItems().clear();
            request.getItems().forEach(itemRequest -> {
                ExpenseItem item = expenseMapper.toItemEntity(itemRequest);
                item.setId(UUID.randomUUID().toString());
                expense.addItem(item);
            });
        }

        // Update images if provided (replace all)
        if (request.getImages() != null) {
            expense.getImages().clear();
            request.getImages().forEach(imageRequest -> {
                ExpenseImage image = expenseMapper.toImageEntity(imageRequest);
                image.setId(UUID.randomUUID().toString());
                if (image.getUrl() == null && image.getS3Key() != null) {
                    image.setUrl(s3Service.getPresignedUrl(image.getS3Key()));
                }
                expense.addImage(image);
            });
        }

        Expense updatedExpense = expenseRepository.save(expense);
        log.info("Updated expense with ID: {}", id);

        return expenseMapper.toResponse(updatedExpense);
    }

    @Override
    public void deleteExpense(String id) {
        log.debug("Deleting expense with ID: {}", id);

        String userId = userContextHolder.requireUserId();

        if (!expenseRepository.existsByIdAndUserId(id, userId)) {
            throw new EntityNotFoundException("Expense", id);
        }

        Expense expense = expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Expense", id));

        // TODO: Delete associated S3 objects when S3 integration is complete
        expense.getImages().forEach(image -> {
            if (image.getS3Key() != null) {
                s3Service.deleteObject(image.getS3Key());
            }
        });

        expenseRepository.delete(expense);
        log.info("Deleted expense with ID: {}", id);
    }
}

