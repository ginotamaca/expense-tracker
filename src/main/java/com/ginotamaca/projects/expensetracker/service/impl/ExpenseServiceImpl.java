package com.ginotamaca.projects.expensetracker.service.impl;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseImage;
import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseItem;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.domain.enums.ImageType;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.request.UpdateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseImageResponse;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseResponse;
import com.ginotamaca.projects.expensetracker.exception.BadRequestException;
import com.ginotamaca.projects.expensetracker.exception.EntityNotFoundException;
import com.ginotamaca.projects.expensetracker.mapper.ExpenseImageMapper;
import com.ginotamaca.projects.expensetracker.mapper.ExpenseMapper;
import com.ginotamaca.projects.expensetracker.repository.ExpenseImageRepository;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;
import java.util.UUID;

/**
 * Implementation of ExpenseService.
 * Handles business logic for expense operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ExpenseServiceImpl implements ExpenseService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10MB

    private final ExpenseRepository expenseRepository;
    private final ExpenseImageRepository expenseImageRepository;
    private final ExpenseMapper expenseMapper;
    private final ExpenseImageMapper expenseImageMapper;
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

    @Override
    public ExpenseImageResponse uploadImage(String expenseId, MultipartFile file, ImageType imageType) {
        log.debug("Uploading image for expense ID: {}", expenseId);

        String userId = userContextHolder.requireUserId();

        // 1. Validate file
        validateFile(file);

        // 2. Verify user owns the expense
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Expense", expenseId));

        // 3. Generate S3 key
        String s3Key = generateS3Key(userId, file.getOriginalFilename());

        // 4. Upload to S3
        String url;
        try {
            url = s3Service.uploadFile(
                    file.getInputStream(),
                    file.getContentType(),
                    s3Key,
                    file.getSize()
            );
        } catch (IOException e) {
            log.error("Failed to read file input stream for expense: {}", expenseId, e);
            throw new RuntimeException("Failed to process uploaded file", e);
        }

        // 5. Persist metadata
        ExpenseImage expenseImage = ExpenseImage.builder()
                .id(UUID.randomUUID().toString())
                .expense(expense)
                .s3Key(s3Key)
                .url(url)
                .contentType(file.getContentType())
                .sizeBytes(file.getSize())
                .imageType(imageType != null ? imageType : ImageType.RECEIPT)
                .build();

        ExpenseImage savedImage = expenseImageRepository.save(expenseImage);
        log.info("Uploaded image with ID: {} for expense: {}", savedImage.getId(), expenseId);

        return expenseImageMapper.toResponse(savedImage);
    }

    /**
     * Validate the uploaded file for content type and size.
     *
     * @param file the file to validate
     * @throws BadRequestException if validation fails
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required and cannot be empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException(
                    "Invalid file type. Allowed types: " + String.join(", ", ALLOWED_CONTENT_TYPES));
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException(
                    "File size exceeds maximum allowed size of " + (MAX_FILE_SIZE_BYTES / (1024 * 1024)) + "MB");
        }
    }

    /**
     * Generate S3 key in format: receipts/{year}/{month}/{userId}/{uuid}.{extension}
     *
     * @param userId   the user ID
     * @param filename the original filename
     * @return the generated S3 key
     */
    private String generateS3Key(String userId, String filename) {
        YearMonth now = YearMonth.now();
        String extension = getFileExtension(filename);
        String uuid = UUID.randomUUID().toString();

        return String.format("receipts/%d/%02d/%s/%s.%s",
                now.getYear(),
                now.getMonthValue(),
                userId,
                uuid,
                extension);
    }

    /**
     * Extract file extension from filename.
     *
     * @param filename the filename
     * @return the file extension (without dot)
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "jpg"; // default extension
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}

