package com.ginotamaca.projects.expensetracker.mapper;

import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseImage;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseImageResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for ExpenseImage entity and DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ExpenseImageMapper {

    @Mapping(target = "expenseId", expression = "java(image.getExpense() != null ? image.getExpense().getId() : null)")
    ExpenseImageResponse toResponse(ExpenseImage image);
}

