package com.library.reports.dto;

public class BookReportDTO {
    private long bookId;
    private String title;
    private String author;
    private long borrowCount;

    public BookReportDTO(long bookId, String title, String author, long borrowCount) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.borrowCount = borrowCount;
    }

    public long getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public long getBorrowCount() { return borrowCount; }
}
