package com.library.reports.dto;

public class BookReportDTO {
    private String title;
    private String author;
    private long totalLoans;

    public BookReportDTO(String title, String author, long totalLoans) {
        this.title = title;
        this.author = author;
        this.totalLoans = totalLoans;
    }

    // Getters y setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public long getTotalLoans() { return totalLoans; }
    public void setTotalLoans(long totalLoans) { this.totalLoans = totalLoans; }
}
