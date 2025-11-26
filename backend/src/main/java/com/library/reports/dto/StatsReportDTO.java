package com.library.reports.dto;

public class StatsReportDTO {
    private String category;
    private long totalLoans;

    public StatsReportDTO(String category, long totalLoans) {
        this.category = category;
        this.totalLoans = totalLoans;
    }

    public String getCategory() { return category; }
    public long getTotalLoans() { return totalLoans; }
}
