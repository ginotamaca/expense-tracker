package com.ginotamaca.projects.expensetracker.mapper;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseImage;
import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseItem;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseItemRequest;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.request.ImageRequest;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseImageResponse;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseItemResponse;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.util.List;

/**
 * MapStruct mapper for Expense entity and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ExpenseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "images", ignore = true)
    Expense toEntity(CreateExpenseRequest request);

    @Mapping(target = "categoryDisplayName", expression = "java(expense.getCategory() != null ? expense.getCategory().getDisplayName() : null)")
    ExpenseResponse toResponse(Expense expense);

    List<ExpenseResponse> toResponseList(List<Expense> expenses);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "expense", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "totalPrice", expression = "java(calculateTotalPrice(request))")
    ExpenseItem toItemEntity(CreateExpenseItemRequest request);

    ExpenseItemResponse toItemResponse(ExpenseItem item);

    List<ExpenseItemResponse> toItemResponseList(List<ExpenseItem> items);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "expense", ignore = true)
    @Mapping(target = "uploadedAt", ignore = true)
    @Mapping(target = "contentType", ignore = true)
    @Mapping(target = "sizeBytes", ignore = true)
    @Mapping(source = "type", target = "imageType")
    ExpenseImage toImageEntity(ImageRequest request);

    @Mapping(target = "expenseId", expression = "java(image.getExpense() != null ? image.getExpense().getId() : null)")
    ExpenseImageResponse toImageResponse(ExpenseImage image);

    List<ExpenseImageResponse> toImageResponseList(List<ExpenseImage> images);

    default BigDecimal calculateTotalPrice(CreateExpenseItemRequest request) {
        if (request.getUnitPrice() == null) {
            return BigDecimal.ZERO;
        }
        int quantity = request.getQuantity() != null ? request.getQuantity() : 1;
        return request.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }
}

