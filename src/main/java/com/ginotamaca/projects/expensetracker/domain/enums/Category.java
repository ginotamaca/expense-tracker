package com.ginotamaca.projects.expensetracker.domain.enums;

/**
 * Expense category enumeration.
 * Stored as VARCHAR(50) in the database.
 */
public enum Category {
    FOOD("Food & Dining"),
    TRANSPORTATION("Transportation"),
    GROCERIES("Groceries"),
    RENT("Rent & Housing"),
    UTILITIES("Utilities"),
    ENTERTAINMENT("Entertainment"),
    HEALTH("Health & Medical"),
    EDUCATION("Education"),
    SHOPPING("Shopping"),
    TRAVEL("Travel"),
    PERSONAL_CARE("Personal Care"),
    INSURANCE("Insurance"),
    SAVINGS("Savings & Investments"),
    GIFTS("Gifts & Donations"),
    OTHER("Other");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

