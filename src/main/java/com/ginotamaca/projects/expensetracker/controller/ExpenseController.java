package com.ginotamaca.projects.expensetracker.controller;

import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.domain.enums.ImageType;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.request.UpdateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseImageResponse;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseResponse;
import com.ginotamaca.projects.expensetracker.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;

/**
 * REST Controller for Expense operations.
 * Base path: /api/v1/expenses
 */
@RestController
@RequestMapping("/api/v1/expenses")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Expenses", description = "Expense management API")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @Operation(summary = "Create a new expense", description = "Creates a new expense with optional items and images")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Expense created successfully",
                    headers = @Header(name = "Location", description = "URI of the created expense"),
                    content = @Content(schema = @Schema(implementation = ExpenseResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody CreateExpenseRequest request) {

        log.info("Received request to create expense");
        ExpenseResponse response = expenseService.createExpense(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "List expenses", description = "Returns a paginated list of expenses with optional filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expenses retrieved successfully")
    })
    public ResponseEntity<Page<ExpenseResponse>> listExpenses(
            @Parameter(description = "Filter expenses from this date (inclusive)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,

            @Parameter(description = "Filter expenses to this date (inclusive)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,

            @Parameter(description = "Minimum expense amount")
            @RequestParam(required = false) BigDecimal minAmount,

            @Parameter(description = "Maximum expense amount")
            @RequestParam(required = false) BigDecimal maxAmount,

            @Parameter(description = "Filter by category")
            @RequestParam(required = false) Category category,

            @Parameter(description = "Search text in description")
            @RequestParam(required = false) String search,

            @PageableDefault(size = 20, sort = "expenseDate", direction = Sort.Direction.DESC)
            Pageable pageable) {

        log.info("Received request to list expenses with filters");
        Page<ExpenseResponse> response = expenseService.listExpenses(
                from, to, minAmount, maxAmount, category, search, pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID", description = "Returns a single expense by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expense found",
                    content = @Content(schema = @Schema(implementation = ExpenseResponse.class))),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @Parameter(description = "Expense ID (UUID)")
            @PathVariable String id) {

        log.info("Received request to get expense with ID: {}", id);
        ExpenseResponse response = expenseService.getExpenseById(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update expense", description = "Partially updates an expense. Only provided fields will be updated.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expense updated successfully",
                    content = @Content(schema = @Schema(implementation = ExpenseResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    public ResponseEntity<ExpenseResponse> updateExpense(
            @Parameter(description = "Expense ID (UUID)")
            @PathVariable String id,
            @Valid @RequestBody UpdateExpenseRequest request) {

        log.info("Received request to update expense with ID: {}", id);
        ExpenseResponse response = expenseService.updateExpense(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete expense", description = "Deletes an expense and its associated items and images")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Expense deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    public ResponseEntity<Void> deleteExpense(
            @Parameter(description = "Expense ID (UUID)")
            @PathVariable String id) {

        log.info("Received request to delete expense with ID: {}", id);
        expenseService.deleteExpense(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{expenseId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload receipt image",
            description = "Uploads a receipt image to an expense. Allowed types: image/jpeg, image/png, image/webp. Max size: 10MB")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Image uploaded successfully",
                    content = @Content(schema = @Schema(implementation = ExpenseImageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid file type, size, or empty file"),
            @ApiResponse(responseCode = "404", description = "Expense not found")
    })
    public ResponseEntity<ExpenseImageResponse> uploadImage(
            @Parameter(description = "Expense ID (UUID)")
            @PathVariable String expenseId,

            @Parameter(description = "Image file (JPEG, PNG, or WebP)")
            @RequestParam("file") MultipartFile file,

            @Parameter(description = "Image type (RECEIPT or OTHER)")
            @RequestParam(value = "imageType", defaultValue = "RECEIPT") ImageType imageType) {

        log.info("Received request to upload image for expense ID: {}", expenseId);
        ExpenseImageResponse response = expenseService.uploadImage(expenseId, file, imageType);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
