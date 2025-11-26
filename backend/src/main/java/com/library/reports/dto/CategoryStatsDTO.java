package com.library.reports.dto;

public class CategoryStatsDTO {
    private long categoryId;
    private String categoryName;
    private long totalLoans;

    public CategoryStatsDTO(long categoryId, String categoryName, long totalLoans) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalLoans = totalLoans;
    }

    public long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public long getTotalLoans() { return totalLoans; }
}
