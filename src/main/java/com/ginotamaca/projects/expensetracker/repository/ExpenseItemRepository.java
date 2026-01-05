package com.ginotamaca.projects.expensetracker.repository;

import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for ExpenseItem entity.
 */
@Repository
public interface ExpenseItemRepository extends JpaRepository<ExpenseItem, String> {

    List<ExpenseItem> findByExpenseId(String expenseId);

    void deleteByExpenseId(String expenseId);
}

