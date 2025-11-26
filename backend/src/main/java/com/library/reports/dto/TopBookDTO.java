package com.library.reports.dto;

public class TopBookDTO {
    private long bookId;
    private String title;
    private long totalLoans;

    public TopBookDTO(long bookId, String title, long totalLoans) {
        this.bookId = bookId;
        this.title = title;
        this.totalLoans = totalLoans;
    }

    public long getBookId() { return bookId; }
    public String getTitle() { return title; }
    public long getTotalLoans() { return totalLoans; }
}
