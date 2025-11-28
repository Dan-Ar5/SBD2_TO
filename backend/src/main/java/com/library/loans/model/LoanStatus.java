package com.library.loans.model;

public enum LoanStatus {
    ACTIVE,
    OVERDUE,
    RETURNED;

    public String toString() {
        return name().toLowerCase();
    }

    public static LoanStatus fromString(String status) {
        return valueOf(status.toUpperCase());
    }
}