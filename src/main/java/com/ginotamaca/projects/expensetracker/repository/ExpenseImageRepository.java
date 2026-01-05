package com.ginotamaca.projects.expensetracker.repository;

import com.ginotamaca.projects.expensetracker.domain.entity.ExpenseImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for ExpenseImage entity.
 */
@Repository
public interface ExpenseImageRepository extends JpaRepository<ExpenseImage, String> {

    List<ExpenseImage> findByExpenseId(String expenseId);

    void deleteByExpenseId(String expenseId);
}

