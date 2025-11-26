package com.library.reports.dto;

public class StatsReportDTO {
    private long categoryId;
    private String categoryName;
    private int totalLoans;

    public StatsReportDTO(long categoryId, String categoryName, int totalLoans) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalLoans = totalLoans;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getTotalLoans() {
        return totalLoans;
    }
}
