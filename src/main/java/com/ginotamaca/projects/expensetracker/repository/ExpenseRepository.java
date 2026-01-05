package com.ginotamaca.projects.expensetracker.repository;

import com.ginotamaca.projects.expensetracker.domain.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Expense entity.
 * Supports JpaSpecificationExecutor for dynamic filtering.
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, String>, JpaSpecificationExecutor<Expense> {

    Optional<Expense> findByIdAndUserId(String id, String userId);

    Page<Expense> findAllByUserId(String userId, Pageable pageable);

    boolean existsByIdAndUserId(String id, String userId);

    void deleteByIdAndUserId(String id, String userId);

}
