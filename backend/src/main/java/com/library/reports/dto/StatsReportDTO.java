package com.library.reports.dto;

public class StatsReportDTO {
    private String category;
    private long totalBooks;
    private long totalLoans;

    public StatsReportDTO(String category, long totalBooks, long totalLoans) {
        this.category = category;
        this.totalBooks = totalBooks;
        this.totalLoans = totalLoans;
    }

    // Getters y setters
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getTotalBooks() { return totalBooks; }
    public void setTotalBooks(long totalBooks) { this.totalBooks = totalBooks; }

    public long getTotalLoans() { return totalLoans; }
    public void setTotalLoans(long totalLoans) { this.totalLoans = totalLoans; }
}
