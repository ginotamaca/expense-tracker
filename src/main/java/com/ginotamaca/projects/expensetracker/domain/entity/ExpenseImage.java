package com.ginotamaca.projects.expensetracker.domain.entity;

import com.ginotamaca.projects.expensetracker.domain.enums.ImageType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * ExpenseImage entity representing an image/receipt attached to an expense.
 */
@Entity
@Table(name = "expense_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseImage {

    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false, columnDefinition = "char(36)")
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;

    @Column(name = "s3_key", length = 512)
    private String s3Key;

    @Column(name = "url", length = 1024)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 50, nullable = false, columnDefinition = "varchar(50)")
    private ImageType type;

    @Column(name = "uploaded_at")
    private Instant uploadedAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        uploadedAt = Instant.now();
    }
}

